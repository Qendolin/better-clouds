package com.qendolin.betterclouds.generator;

import com.qendolin.betterclouds.config.ConfigManager;
import com.qendolin.betterclouds.config.migration.ConfigV1;
import com.qendolin.betterclouds.config.preset.CloudPreset;
import lombok.Getter;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.NoiseStack;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

import java.util.Arrays;
import java.util.List;

public class Sampler {
    /**
     * -1, 0, 1, 2     - Default with frequent clumps of clouds<br>
     * -2, -1, 0, 1, 2 - Pretty big, sparse fields of clouds and fields of clear sky, maybe too big for 32 Chunks of render distance<br>
     * -2, 0, 1, 2     - Medium heaps of clouds with fields of clear sky, no problem for 32 Chunks<br>
     * 0, 1, 2         - Many spots of small clouds with some medium holes of clear sky<br>
     *
     * <p>Run SamplerTest.java to visualize the noise function</p>
     */
    @SuppressWarnings("unchecked")
    public static final List<Integer>[] OCTAVE_OPTIONS = new List[] {
            List.of(-1, 0, 1, 2),
            List.of(-2, -1, 0, 1, 2),
            List.of(-2, 0, 1, 2),
            List.of(0, 1, 2)
    };

    public static final float REGION_SIZE = 2048;
    public static final float BASE_FUZZINESS = 0.9f;
    static int SAMPLE_CALLS = 0;

    @Getter
    private final long seed;

    private final SimplexNoise regionNoise;
    private final SimplexNoise coverageNoise;
    private final List<NoiseStack> detailNoises;

    public Sampler(long seed) {
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(seed));
        WorldgenRandom regionRandom = new WorldgenRandom(new LegacyRandomSource(random.nextInt()));
        this.seed = seed;

        CloudPreset options = ConfigManager.preset();

        regionNoise = new SimplexNoise(regionRandom);
        coverageNoise = new SimplexNoise(random);
        detailNoises = options.noiseOctaves
                .stream().map(octave -> createDetailNoise(random, octave)).toList();
    }

    /**
     * For testing only
     */
    public Sampler() {
        this.seed = -2606972703567508597L;
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(seed));
        WorldgenRandom regionRandom = new WorldgenRandom(new LegacyRandomSource(random.nextInt()));

        ConfigV1 options = new ConfigV1();
        options.noisePreset().octaves = Arrays.asList(
                Arrays.asList(-1, 0, 1, 2),
                Arrays.asList(-2, -1, 0, 1, 2),
                Arrays.asList(-2, 0, 1, 2),
                Arrays.asList(0, 1, 2)
        );

        regionNoise = new SimplexNoise(regionRandom);
        coverageNoise = new SimplexNoise(random);
        detailNoises = options.noisePreset().octaves
                .stream().map(octave -> createDetailNoise(random, octave)).toList();
    }

    private static NoiseStack createDetailNoise(WorldgenRandom random, List<Integer> octaves) {
        var builder = NoiseStack.builder();
        int min = octaves.stream().mapToInt(Integer::intValue).min().orElseThrow();
        int max = octaves.stream().mapToInt(Integer::intValue).max().orElseThrow();
        double normalization = Math.pow(2, max - min + 1) - 1;
        for (int octave = max; octave >= min; octave--) {
            var noise = new SimplexNoise(random, false);
            if (octaves.contains(octave)) {
                builder.add(noise, Math.pow(2, octave), (float) (Math.pow(2, max - octave) / normalization));
            }
        }
        return builder.build();
    }

    // Jenkins hash function (seed does not have to be prime)
    public static long hash(long seed, int... values) {
        long hash = seed;
        for (int value : values) {
            hash += value;
            hash += hash << 10;
            hash ^= hash >>> 6;
        }
        hash += hash << 3;
        hash ^= hash >> 11;
        hash += hash << 15;
        return hash;
    }

    // https://stackoverflow.com/a/17479300/7448536
    // Distribution is very uniform from my testing
    public static float hashToFloat(long seed, int... values) {
        int hash = Long.hashCode(hash(seed, values));

        int ieeeMantissa = 0x007FFFFF;
        int ieeeOne = 0x3F800000;

        hash &= ieeeMantissa;
        hash |= ieeeOne;
        float f = Float.intBitsToFloat(hash);
        return f - 1;
    }

    public float randomOffsetX(int x, int z, int pass) {
        return hashToFloat(seed, 'S', x, z, 'X', pass);
    }

    public float randomOffsetZ(int x, int z, int pass) {
        return hashToFloat(seed, 'S', x, z, 'Z', pass);
    }

    public float sample(int x, int z, float cloudiness, float fuzziness, float scale) {
        SAMPLE_CALLS++;
        double value;

        // TODO: A vanilla like cloud distribution is not possible with this function
        if (detailNoises.size() > 1) {
            double regionNoiseValue = (regionNoise.get(x / REGION_SIZE, z / REGION_SIZE) * 0.5 + 0.5) * detailNoises.size();
            int noiseInd = (int) regionNoiseValue;
            NoiseStack noise1 = detailNoises.get(noiseInd), noise2 = detailNoises.get((noiseInd + 1) % detailNoises.size());

            value = Mth.lerp(
                    Math.pow(java.lang.Math.clamp(regionNoiseValue - noiseInd, 0, 1), 5),
                    noise1.get(x / scale / 128f, z / scale / 128f),
                    noise2.get(x / scale / 128f, z / scale / 128f)
            );
        } else {
            value = detailNoises.getFirst().get(x / scale / 128f, z / scale / 128f);
        }

        value = value / 2 + 0.5;
        value = (value - (1 - cloudiness)) / cloudiness;
        value *= smoothstep(-0.6 * cloudiness - 0.5, -0.6 * cloudiness, coverageNoise.get(x / 1024f, z / 1024f));

        float random = hashToFloat(seed, 'B', x, z);
        if (random > value + (BASE_FUZZINESS - fuzziness)) value = 0;
        return (float) value;
    }

    // https://stackoverflow.com/a/50815919/7448536
    double smoothstep(double edge0, double edge1, double x) {
        // Scale, bias and saturate x to 0..1 range
        x = java.lang.Math.clamp((x - edge0) / (edge1 - edge0), 0.0f, 1.0f);
        // Evaluate polynomial
        return x * x * (3 - 2 * x);
    }
}
