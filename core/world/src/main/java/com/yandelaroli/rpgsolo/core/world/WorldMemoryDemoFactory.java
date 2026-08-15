package com.yandelaroli.rpgsolo.core.world;

import com.yandelaroli.rpgsolo.core.model.CityStatus;
import com.yandelaroli.rpgsolo.core.model.NpcStatus;

import java.util.ArrayList;
import java.util.List;

public final class WorldMemoryDemoFactory {
    public static final String SOURCE_ID = "module-6-world-lab";
    public static final String ALIVE_NPC_ID = "watcher-iara";
    public static final String DEAD_NPC_ID = "messenger-orrin";
    public static final String SAVED_CITY_ID = "lantern-bridge";
    public static final String DESTROYED_CITY_ID = "ashen-hollow";
    public static final String QUEST_ID = "bridge-crisis";
    public static final String ENEMY_FACTION_ID = "broken-seal-conspiracy";
    public static final String BETRAYED_CHARACTER_ID = "merchant-sera";
    public static final String FOUND_ITEM_ID = "forged-seal-mold";
    public static final String DECISION_ID = "bridge-verdict";

    private WorldMemoryDemoFactory() {}

    public static List<WorldMemoryUpdate> populate(WorldMemoryEngine engine) {
        List<WorldMemoryUpdate> updates = new ArrayList<>();
        updates.add(engine.recordNpcStatus(
                ALIVE_NPC_ID,
                NpcStatus.ALIVE,
                SOURCE_ID,
                "A vigia Iara sobreviveu à crise da ponte."
        ));
        updates.add(engine.recordNpcStatus(
                DEAD_NPC_ID,
                NpcStatus.DEAD,
                SOURCE_ID,
                "O mensageiro Orrin morreu antes de revelar seu contratante."
        ));
        updates.add(engine.recordCityStatus(
                SAVED_CITY_ID,
                CityStatus.SAVED,
                SOURCE_ID,
                "A Travessia da Lanterna foi salva e voltou a receber viajantes."
        ));
        updates.add(engine.recordCityStatus(
                DESTROYED_CITY_ID,
                CityStatus.DESTROYED,
                SOURCE_ID,
                "Cinzavela foi destruída durante a retirada dos conspiradores."
        ));
        updates.add(engine.completeQuest(
                QUEST_ID,
                "evidence",
                SOURCE_ID,
                "A crise da ponte foi concluída com provas da falsificação."
        ));
        updates.add(engine.markFactionEnemy(
                ENEMY_FACTION_ID,
                SOURCE_ID,
                "A Conspiração do Selo Partido passou a tratar o personagem como inimigo."
        ));
        updates.add(engine.recordBetrayal(
                BETRAYED_CHARACTER_ID,
                SOURCE_ID,
                "A confiança da mercadora Sera foi traída diante do conselho."
        ));
        updates.add(engine.recordItemFound(
                FOUND_ITEM_ID,
                SOURCE_ID,
                "O molde usado para forjar o selo foi encontrado."
        ));
        updates.add(engine.recordImportantDecision(
                DECISION_ID,
                "reopen-with-evidence",
                SOURCE_ID,
                "O personagem decidiu reabrir a ponte apresentando as provas."
        ));
        return updates;
    }
}
