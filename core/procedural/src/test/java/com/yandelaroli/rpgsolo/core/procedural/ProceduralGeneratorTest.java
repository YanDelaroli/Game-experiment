package com.yandelaroli.rpgsolo.core.procedural;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.ProceduralContentType;
import com.yandelaroli.rpgsolo.core.model.ProceduralRecord;

import org.junit.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

public class ProceduralGeneratorTest {
    private final ProceduralGenerator generator = new ProceduralGenerator();
    private final GenerationContext context = new GenerationContext(
            6,
            ProceduralBiome.MIST_MARSH
    );

    @Test
    public void sameSeedAndContextProduceIdenticalContent() {
        for (ProceduralContentType type : ProceduralContentType.values()) {
            GeneratedContent first = generator.generate(type, 987654321L, context);
            GeneratedContent second = generator.generate(type, 987654321L, context);
            assertEquals(first, second);
        }
    }

    @Test
    public void differentSeedsChangeGeneratedIdentity() {
        GeneratedContent first = generator.generate(ProceduralContentType.TREASURE, 11L, context);
        GeneratedContent second = generator.generate(ProceduralContentType.TREASURE, 12L, context);

        assertNotEquals(first.getId(), second.getId());
        assertNotEquals(first, second);
    }

    @Test
    public void generatesEverySecondaryContentCategoryWithContext() {
        ProceduralEngine engine = new ProceduralEngine(
                com.yandelaroli.rpgsolo.core.model.ProceduralProgress.initial(123L)
        );
        List<GeneratedContent> contents = engine.generateAll(context);

        assertEquals(6, contents.size());
        assertEquals(
                EnumSet.allOf(ProceduralContentType.class),
                contents.stream().map(GeneratedContent::getType).collect(Collectors.toSet())
        );
        assertTrue(contents.stream().allMatch(content ->
                content.getDetails().get("Bioma").equals(ProceduralBiome.MIST_MARSH.getDisplayName())
                        && content.getDetails().get("Nível de referência").equals("6")
        ));
    }

    @Test
    public void enemyStatisticsScaleWithReferenceLevel() {
        GeneratedContent low = generator.generate(
                ProceduralContentType.ENEMY,
                4455L,
                new GenerationContext(1, ProceduralBiome.STONE_HIGHLANDS)
        );
        GeneratedContent high = generator.generate(
                ProceduralContentType.ENEMY,
                4455L,
                new GenerationContext(18, ProceduralBiome.STONE_HIGHLANDS)
        );

        assertTrue(Integer.parseInt(high.getDetails().get("Nível"))
                > Integer.parseInt(low.getDetails().get("Nível")));
        assertTrue(Integer.parseInt(high.getDetails().get("Vida"))
                > Integer.parseInt(low.getDetails().get("Vida")));
    }

    @Test
    public void generatedEnemyAndQuestExposePlayableHooks() {
        GeneratedContent enemy = generator.generate(ProceduralContentType.ENEMY, 31L, context);
        GeneratedContent quest = generator.generate(ProceduralContentType.SIDE_QUEST, 32L, context);

        assertTrue(enemy.getDetails().containsKey("Ataque"));
        assertTrue(enemy.getDetails().containsKey("Dano"));
        assertTrue(enemy.getDetails().containsKey("Comportamento"));
        assertTrue(quest.getDetails().containsKey("Objetivo"));
        assertTrue(quest.getDetails().containsKey("Complicação"));
        assertTrue(quest.getDetails().containsKey("Solução alternativa"));
    }

    @Test
    public void rejectsReferenceLevelsOutsideCharacterLimits() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GenerationContext(0, ProceduralBiome.FRONTIER_ROADS)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new GenerationContext(21, ProceduralBiome.FRONTIER_ROADS)
        );
    }

    @Test
    public void allTablesRespectPersistentRecordLimitsAcrossContexts() {
        for (ProceduralBiome biome : ProceduralBiome.values()) {
            for (int level = 1; level <= 20; level++) {
                GenerationContext sampledContext = new GenerationContext(level, biome);
                for (ProceduralContentType type : ProceduralContentType.values()) {
                    for (long seed = 1; seed <= 20; seed++) {
                        GeneratedContent content = generator.generate(type, seed, sampledContext);
                        content.toRecord(1, seed);
                        assertTrue(content.getDetails().size() <= ProceduralRecord.MAX_DETAILS);
                    }
                }
            }
        }
    }
}
