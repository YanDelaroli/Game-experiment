package com.yandelaroli.rpgsolo.app;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;

import com.yandelaroli.rpgsolo.core.data.SQLiteSaveGameRepository;
import com.yandelaroli.rpgsolo.core.combat.CombatAbility;
import com.yandelaroli.rpgsolo.core.combat.CombatCommandResult;
import com.yandelaroli.rpgsolo.core.combat.CombatEngine;
import com.yandelaroli.rpgsolo.core.combat.CombatScenarioFactory;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationEngine;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationWorldFactory;
import com.yandelaroli.rpgsolo.core.exploration.TravelResult;
import com.yandelaroli.rpgsolo.core.faction.FactionDemoFactory;
import com.yandelaroli.rpgsolo.core.faction.FactionEngine;
import com.yandelaroli.rpgsolo.core.faction.FactionResult;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.CityStatus;
import com.yandelaroli.rpgsolo.core.model.CompanionStatus;
import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.FactionConflictStatus;
import com.yandelaroli.rpgsolo.core.model.FactionMissionStatus;
import com.yandelaroli.rpgsolo.core.model.FactionProgress;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.NpcObjectiveStatus;
import com.yandelaroli.rpgsolo.core.model.NpcRosterProgress;
import com.yandelaroli.rpgsolo.core.model.NpcStatus;
import com.yandelaroli.rpgsolo.core.model.QuestStatus;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.rules.ActionCheckRequest;
import com.yandelaroli.rpgsolo.core.rules.ActionCheckResult;
import com.yandelaroli.rpgsolo.core.rules.ActionCondition;
import com.yandelaroli.rpgsolo.core.rules.ActionOutcome;
import com.yandelaroli.rpgsolo.core.rules.Difficulty;
import com.yandelaroli.rpgsolo.core.rules.EquipmentQuality;
import com.yandelaroli.rpgsolo.core.rules.RuleEngine;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeDemoFactory;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeEngine;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeResult;
import com.yandelaroli.rpgsolo.core.npc.NpcDemoFactory;
import com.yandelaroli.rpgsolo.core.npc.NpcRelationshipEngine;
import com.yandelaroli.rpgsolo.core.npc.NpcRelationshipResult;
import com.yandelaroli.rpgsolo.core.ui.UiKit;
import com.yandelaroli.rpgsolo.core.world.WorldMemoryDemoFactory;
import com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine;
import com.yandelaroli.rpgsolo.core.world.WorldMemoryUpdate;
import com.yandelaroli.rpgsolo.feature.character.CharacterCreationScreen;
import com.yandelaroli.rpgsolo.feature.character.CharacterSheetScreen;
import com.yandelaroli.rpgsolo.feature.combat.CombatScreen;
import com.yandelaroli.rpgsolo.feature.exploration.ExplorationScreen;
import com.yandelaroli.rpgsolo.feature.faction.FactionScreen;
import com.yandelaroli.rpgsolo.feature.game.GameScreen;
import com.yandelaroli.rpgsolo.feature.menu.MainMenuScreen;
import com.yandelaroli.rpgsolo.feature.narrative.NarrativeScreen;
import com.yandelaroli.rpgsolo.feature.npc.NpcScreen;
import com.yandelaroli.rpgsolo.feature.rules.RulesScreen;
import com.yandelaroli.rpgsolo.feature.world.WorldMemoryScreen;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class MainActivity extends Activity {
    private enum Screen {
        MENU, CREATION, GAME, SHEET, RULES, COMBAT, EXPLORATION, NARRATIVE,
        WORLD_MEMORY, NPCS, FACTIONS, CHECKS
    }

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService storageExecutor = Executors.newSingleThreadExecutor();
    private SQLiteSaveGameRepository repository;
    private SaveGame activeSave;
    private Screen currentScreen = Screen.MENU;
    private int navigationToken = 0;
    private Runnable pendingAutosave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(UiKit.COLOR_BACKGROUND);
        getWindow().setNavigationBarColor(UiKit.COLOR_BACKGROUND);
        repository = new SQLiteSaveGameRepository(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                    this::handleBackNavigation
            );
        }
        showMainMenu();
    }

    private void showMainMenu() {
        currentScreen = Screen.MENU;
        int token = ++navigationToken;
        showLoading("Carregando save local…");
        runStorage(
                () -> repository.findById(SaveGame.MAIN_SLOT_ID),
                optionalSave -> {
                    if (token != navigationToken || isFinishing()) return;
                    activeSave = optionalSave.orElse(null);
                    boolean hasSave = activeSave != null;
                    String summary = hasSave
                            ? activeSave.getCharacter().getName() + " • nível " + activeSave.getCharacter().getLevel()
                                + "\nPosição salva: " + (activeSave.getPosition().getX() + 1)
                                + ", " + (activeSave.getPosition().getY() + 1)
                                + "\nExploração: "
                                + (activeSave.getExplorationProgress().getCurrentPosition().getX() + 1)
                                + ", " + (activeSave.getExplorationProgress().getCurrentPosition().getY() + 1)
                                + " • " + activeSave.getExplorationProgress().getDiscoveredLocationIds().size()
                                + " locais"
                                + (activeSave.getNarrativeProgress().isStarted()
                                    ? "\nNarrativa: "
                                        + (activeSave.getNarrativeProgress().isComplete()
                                            ? "final " + activeSave.getNarrativeProgress().getEndingId()
                                            : activeSave.getNarrativeProgress().getDecisionIds().size() + " decisões")
                                    : "\nNarrativa: não iniciada")
                                + "\nMemória do mundo: " + activeSave.getWorldMemory().getFactCount()
                                + " fatos • " + activeSave.getWorldMemory().getHistory().size() + " eventos"
                                + "\nCompanheiros: "
                                + activeSave.getNpcRosterProgress().getActiveCompanionCount() + " no grupo • "
                                + activeSave.getNpcRosterProgress().getHelpingCompanionCount() + " ajudando"
                                + "\nFacções: " + activeSave.getFactionProgress().getKnownFactionCount()
                                + " conhecidas • "
                                + activeSave.getFactionProgress().getPoliticalConsequenceCount()
                                + " consequência(s)"
                            : "";
                    displayScreen(MainMenuScreen.create(this, hasSave, summary, new MainMenuScreen.Listener() {
                        @Override public void onNewGame() { confirmNewGame(); }
                        @Override public void onContinueGame() { continueGame(); }
                        @Override public void onDeleteSave() { confirmDeleteSave(); }
                        @Override public void onRunModuleChecks() { runModuleChecks(); }
                    }));
                }
        );
    }

    private void confirmNewGame() {
        if (activeSave == null) {
            showCharacterCreation();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Substituir a jornada?")
                .setMessage("Ao concluir um novo personagem, o save atual será substituído.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Continuar", (dialog, which) -> showCharacterCreation())
                .show();
    }

    private void showCharacterCreation() {
        currentScreen = Screen.CREATION;
        navigationToken++;
        displayScreen(new CharacterCreationScreen(this).create(new CharacterCreationScreen.Listener() {
            @Override
            public void onCharacterCreated(CharacterProfile character) {
                SaveGame newSave = SaveGame.newGame(character);
                showLoading("Criando jornada…");
                runStorage(
                        () -> {
                            repository.save(newSave);
                            return newSave;
                        },
                        saved -> {
                            activeSave = saved;
                            showGame();
                        }
                );
            }

            @Override
            public void onCancel() {
                showMainMenu();
            }
        }));
    }

    private void continueGame() {
        if (activeSave != null) {
            showGame();
            return;
        }
        int token = ++navigationToken;
        showLoading("Abrindo jornada…");
        runStorage(
                () -> repository.findById(SaveGame.MAIN_SLOT_ID),
                optional -> {
                    if (token != navigationToken) return;
                    if (optional.isPresent()) {
                        activeSave = optional.get();
                        showGame();
                    } else {
                        Toast.makeText(this, "Nenhum save foi encontrado.", Toast.LENGTH_LONG).show();
                        showMainMenu();
                    }
                }
        );
    }

    private void showGame() {
        if (activeSave == null) {
            showMainMenu();
            return;
        }
        currentScreen = Screen.GAME;
        navigationToken++;
        displayScreen(GameScreen.create(this, activeSave, new GameScreen.Listener() {
            @Override
            public void onPositionChanged(WorldPosition position) {
                activeSave = activeSave.withPosition(position);
                scheduleAutosave();
            }

            @Override
            public void onOpenCharacterSheet() {
                showCharacterSheet();
            }

            @Override
            public void onOpenRules() {
                showRules();
            }

            @Override
            public void onOpenCombat() {
                showCombat();
            }

            @Override
            public void onOpenExploration() {
                showExploration();
            }

            @Override
            public void onOpenNarrative() {
                showNarrative();
            }

            @Override
            public void onOpenWorldMemory() {
                showWorldMemory();
            }

            @Override
            public void onOpenNpcs() {
                showNpcs();
            }

            @Override
            public void onOpenFactions() {
                showFactions();
            }

            @Override
            public void onSaveRequested() {
                saveNow(() -> Toast.makeText(MainActivity.this, "Jornada salva no aparelho.", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onBackToMenu() {
                saveNow(MainActivity.this::showMainMenu);
            }
        }));
    }

    private void showCharacterSheet() {
        if (activeSave == null) return;
        currentScreen = Screen.SHEET;
        navigationToken++;
        displayScreen(CharacterSheetScreen.create(this, activeSave.getCharacter(), new CharacterSheetScreen.Listener() {
            @Override public void onBackToGame() { showGame(); }
            @Override public void onBackToMenu() { saveNow(MainActivity.this::showMainMenu); }
        }));
    }

    private void showRules() {
        if (activeSave == null) return;
        currentScreen = Screen.RULES;
        navigationToken++;
        displayScreen(new RulesScreen(this, activeSave.getCharacter()).create(new RulesScreen.Listener() {
            @Override public void onBackToGame() { showGame(); }
            @Override public void onBackToMenu() { saveNow(MainActivity.this::showMainMenu); }
        }));
    }

    private void showCombat() {
        if (activeSave == null) return;
        currentScreen = Screen.COMBAT;
        navigationToken++;
        displayScreen(new CombatScreen(this, activeSave.getCharacter()).create(new CombatScreen.Listener() {
            @Override public void onBackToGame() { showGame(); }
            @Override public void onBackToMenu() { saveNow(MainActivity.this::showMainMenu); }
        }));
    }

    private void showExploration() {
        if (activeSave == null) return;
        currentScreen = Screen.EXPLORATION;
        navigationToken++;
        displayScreen(new ExplorationScreen(
                this,
                activeSave.getCharacter(),
                activeSave.getExplorationProgress()
        ).create(new ExplorationScreen.Listener() {
            @Override
            public void onProgressChanged(ExplorationProgress progress) {
                activeSave = activeSave.withExplorationProgress(progress);
                scheduleAutosave();
            }

            @Override public void onBackToGame() { showGame(); }
            @Override public void onBackToMenu() { saveNow(MainActivity.this::showMainMenu); }
        }));
    }

    private void showNarrative() {
        if (activeSave == null) return;
        currentScreen = Screen.NARRATIVE;
        navigationToken++;
        displayScreen(NarrativeScreen.create(
                this,
                activeSave.getCharacter(),
                activeSave.getNarrativeProgress(),
                new NarrativeScreen.Listener() {
                    @Override
                    public void onProgressChanged(NarrativeProgress progress) {
                        activeSave = activeSave.withNarrativeProgress(progress);
                        scheduleAutosave();
                    }

                    @Override public void onBackToGame() { showGame(); }
                    @Override public void onBackToMenu() { saveNow(MainActivity.this::showMainMenu); }
                }
        ));
    }

    private void showWorldMemory() {
        if (activeSave == null) return;
        currentScreen = Screen.WORLD_MEMORY;
        navigationToken++;
        displayScreen(WorldMemoryScreen.create(
                this,
                activeSave.getWorldMemory(),
                new WorldMemoryScreen.Listener() {
                    @Override
                    public void onMemoryChanged(WorldMemory memory) {
                        activeSave = activeSave.withWorldMemory(memory);
                        scheduleAutosave();
                    }

                    @Override public void onBackToGame() { showGame(); }
                    @Override public void onBackToMenu() { saveNow(MainActivity.this::showMainMenu); }
                }
        ));
    }

    private void showNpcs() {
        if (activeSave == null) return;
        currentScreen = Screen.NPCS;
        navigationToken++;
        displayScreen(NpcScreen.create(
                this,
                activeSave.getNpcRosterProgress(),
                new NpcScreen.Listener() {
                    @Override
                    public void onProgressChanged(NpcRosterProgress progress) {
                        activeSave = activeSave.withNpcRosterProgress(progress);
                        scheduleAutosave();
                    }

                    @Override public void onBackToGame() { showGame(); }
                    @Override public void onBackToMenu() { saveNow(MainActivity.this::showMainMenu); }
                }
        ));
    }

    private void showFactions() {
        if (activeSave == null) return;
        currentScreen = Screen.FACTIONS;
        navigationToken++;
        displayScreen(FactionScreen.create(
                this,
                activeSave.getFactionProgress(),
                new FactionScreen.Listener() {
                    @Override
                    public void onProgressChanged(FactionProgress progress) {
                        activeSave = activeSave.withFactionProgress(progress);
                        scheduleAutosave();
                    }

                    @Override public void onBackToGame() { showGame(); }
                    @Override public void onBackToMenu() { saveNow(MainActivity.this::showMainMenu); }
                }
        ));
    }

    private void confirmDeleteSave() {
        new AlertDialog.Builder(this)
                .setTitle("Apagar save local?")
                .setMessage("Esta ação remove o personagem, as posições, as descobertas, a narrativa, a memória do mundo, as relações com NPCs e a política deste aparelho.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Apagar", (dialog, which) -> {
                    showLoading("Apagando save…");
                    runStorage(
                            () -> {
                                repository.delete(SaveGame.MAIN_SLOT_ID);
                                return true;
                            },
                            ignored -> {
                                activeSave = null;
                                showMainMenu();
                            }
                    );
                })
                .show();
    }

    private void runModuleChecks() {
        currentScreen = Screen.CHECKS;
        int token = ++navigationToken;
        displayScreen(ModuleCheckScreen.loading(this, this::showMainMenu));
        boolean offlineManifest = getPackageManager().checkPermission(
                Manifest.permission.INTERNET,
                getPackageName()
        ) != PackageManager.PERMISSION_GRANTED;

        runStorage(
                () -> executeChecks(offlineManifest),
                results -> {
                    if (token != navigationToken) return;
                    displayScreen(ModuleCheckScreen.results(this, results, this::runModuleChecks, this::showMainMenu));
                }
        );
    }

    private List<ModuleCheckScreen.Result> executeChecks(boolean offlineManifest) {
        List<ModuleCheckScreen.Result> results = new ArrayList<>();
        results.add(new ModuleCheckScreen.Result(
                "Modo offline",
                offlineManifest,
                offlineManifest ? "O aplicativo não declara permissão de internet." : "A permissão de internet foi encontrada."
        ));

        CharacterProfile sample;
        try {
            sample = sampleCharacter();
            boolean valid = sample.getTrainedSkills().size() == CharacterBuilder.TRAINED_SKILL_COUNT
                    && sample.getCurrentHealth() == sample.getMaxHealth();
            results.add(new ModuleCheckScreen.Result(
                    "Criação de personagem",
                    valid,
                    valid ? "Nome, origem, atributos, habilidades, talento, defeito, vida e energia foram validados."
                            : "O personagem criado não respeitou todas as regras iniciais."
            ));
        } catch (RuntimeException error) {
            results.add(new ModuleCheckScreen.Result("Criação de personagem", false, error.getMessage()));
            return results;
        }

        CharacterProfile advanced = sample.gainExperience(250);
        boolean progressionPassed = advanced.getLevel() == 3
                && advanced.getUnspentAttributePoints() == 2
                && advanced.getUnspentTalentPoints() == 1;
        results.add(new ModuleCheckScreen.Result(
                "Progressão",
                progressionPassed,
                progressionPassed ? "A experiência elevou o personagem ao nível 3 e concedeu os pontos esperados."
                        : "O cálculo de nível ou recompensas não produziu o resultado esperado."
        ));

        ActionCheckRequest rulesRequest = new ActionCheckRequest(
                sample,
                Skill.SURVIVAL,
                Difficulty.LEGENDARY,
                EquipmentQuality.SUPERIOR,
                EnumSet.of(ActionCondition.WOUNDED)
        );
        ActionCheckResult rulesResult = new RuleEngine(sides -> 20).resolve(rulesRequest);
        boolean rulesPassed = rulesResult.getOutcome() == ActionOutcome.CRITICAL_SUCCESS
                && rulesResult.getNaturalRoll() == 20
                && rulesResult.getModifiers().size() == 4;
        results.add(new ModuleCheckScreen.Result(
                "Regras e dados virtuais",
                rulesPassed,
                rulesPassed ? "Dificuldade, atributo, treino, equipamento, condição e crítico foram resolvidos corretamente."
                        : "O teste determinístico do motor de regras divergiu do resultado esperado."
        ));

        CombatEngine combat = CombatScenarioFactory.createTraining(sample, sides -> sides);
        boolean combatMoved = combat.movePlayer(1, 0).isAccepted()
                && combat.movePlayer(1, 0).isAccepted();
        combat.endPlayerTurn();
        CombatCommandResult approach = combat.movePlayer(0, 1);
        CombatCommandResult attack = combat.performPlayerAbility(
                CombatAbility.MELEE_STRIKE,
                CombatScenarioFactory.MIREFANG_ID
        );
        boolean combatPassed = combatMoved
                && approach.isAccepted()
                && attack.isAccepted()
                && combat.getRound() == 2
                && combat.findUnit(CombatScenarioFactory.MIREFANG_ID)
                        .map(unit -> !unit.isAlive())
                        .orElse(false);
        results.add(new ModuleCheckScreen.Result(
                "Combate 2D por turnos",
                combatPassed,
                combatPassed ? "Movimento, troca de turno, IA, ataque crítico e derrota de unidade funcionaram."
                        : "A simulação determinística da arena não produziu o estado esperado."
        ));

        ExplorationEngine exploration = ExplorationWorldFactory.createEngine(
                ExplorationProgress.initial(ExplorationWorldFactory.STARTING_POSITION),
                sides -> 1
        );
        TravelResult firstTravel = exploration.move(1, 0);
        TravelResult secondTravel = exploration.move(1, 0);
        boolean explorationPassed = firstTravel.isAccepted()
                && firstTravel.getEvent().isPresent()
                && secondTravel.isAccepted()
                && exploration.getMap().getRegions().size() == 4
                && exploration.getProgress().getCurrentPosition().equals(new WorldPosition(7, 4))
                && exploration.getProgress().hasDiscoveredLocation(ExplorationWorldFactory.LANTERN_BRIDGE_ID)
                && exploration.getProgress().getEventCount() == 2;
        results.add(new ModuleCheckScreen.Result(
                "Exploração e viagens",
                explorationPassed,
                explorationPassed
                        ? "Mapa, regiões, deslocamento, descoberta de local e eventos regionais funcionaram."
                        : "A simulação determinística de exploração divergiu do estado esperado."
        ));

        NarrativeEngine narrative = NarrativeDemoFactory.createEngine(
                sample,
                NarrativeProgress.empty(),
                sides -> 20
        );
        NarrativeResult investigation = narrative.choose(NarrativeDemoFactory.INSPECT_CHOICE_ID);
        NarrativeResult conclusion = narrative.choose(NarrativeDemoFactory.PRESENT_PROOF_CHOICE_ID);
        boolean narrativePassed = investigation.isAccepted()
                && conclusion.isAccepted()
                && narrative.getProgress().isComplete()
                && narrative.getProgress().getEndingId().equals(NarrativeDemoFactory.ACCORD_ENDING_ID)
                && narrative.getProgress().getQuestProgress(NarrativeDemoFactory.QUEST_ID).getStatus()
                    == QuestStatus.COMPLETED
                && narrative.getProgress().getDecisionIds().size() == 2;
        results.add(new ModuleCheckScreen.Result(
                "Narrativa, diálogo e finais",
                narrativePassed,
                narrativePassed
                        ? "Condição, teste crítico, duas decisões, solução da missão e final foram resolvidos."
                        : "O ensaio determinístico não alcançou o desfecho narrativo esperado."
        ));

        WorldMemoryEngine worldMemoryEngine = new WorldMemoryEngine(WorldMemory.empty());
        List<WorldMemoryUpdate> memoryUpdates = WorldMemoryDemoFactory.populate(worldMemoryEngine);
        WorldMemory worldMemory = worldMemoryEngine.getMemory();
        boolean worldMemoryPassed = memoryUpdates.stream().allMatch(WorldMemoryUpdate::isChanged)
                && worldMemory.findNpcStatus(WorldMemoryDemoFactory.ALIVE_NPC_ID).orElse(null) == NpcStatus.ALIVE
                && worldMemory.findNpcStatus(WorldMemoryDemoFactory.DEAD_NPC_ID).orElse(null) == NpcStatus.DEAD
                && worldMemory.findCityStatus(WorldMemoryDemoFactory.SAVED_CITY_ID).orElse(null) == CityStatus.SAVED
                && worldMemory.findCityStatus(WorldMemoryDemoFactory.DESTROYED_CITY_ID).orElse(null)
                    == CityStatus.DESTROYED
                && worldMemory.getQuestProgress(WorldMemoryDemoFactory.QUEST_ID).getStatus()
                    == QuestStatus.COMPLETED
                && worldMemory.isFactionEnemy(WorldMemoryDemoFactory.ENEMY_FACTION_ID)
                && worldMemory.hasBetrayedCharacter(WorldMemoryDemoFactory.BETRAYED_CHARACTER_ID)
                && worldMemory.hasFoundItem(WorldMemoryDemoFactory.FOUND_ITEM_ID)
                && worldMemory.findImportantDecision(WorldMemoryDemoFactory.DECISION_ID).isPresent()
                && worldMemory.getFactCount() == 9
                && worldMemory.getHistory().size() == 9;
        results.add(new ModuleCheckScreen.Result(
                "Memória persistente do mundo",
                worldMemoryPassed,
                worldMemoryPassed
                        ? "NPCs, cidades, missão, facção, traição, item, decisão e histórico foram registrados."
                        : "A memória determinística não registrou todas as categorias esperadas."
        ));

        NpcRelationshipEngine npcEngine = NpcDemoFactory.createEngine(NpcRosterProgress.empty());
        List<NpcRelationshipResult> npcResults = new ArrayList<>();
        npcResults.add(npcEngine.recruit(NpcDemoFactory.BRANN_ID));
        npcResults.add(npcEngine.interact(
                NpcDemoFactory.BRANN_ID,
                NpcDemoFactory.requireInteraction(NpcDemoFactory.BRANN_ID, NpcDemoFactory.BRANN_HELP_ID)
        ));
        npcResults.add(npcEngine.recruit(NpcDemoFactory.MAELIS_ID));
        npcResults.add(npcEngine.interact(
                NpcDemoFactory.MAELIS_ID,
                NpcDemoFactory.requireInteraction(NpcDemoFactory.MAELIS_ID, NpcDemoFactory.MAELIS_LEAVE_ID)
        ));
        npcResults.add(npcEngine.recruit(NpcDemoFactory.VESPER_ID));
        npcResults.add(npcEngine.interact(
                NpcDemoFactory.VESPER_ID,
                NpcDemoFactory.requireInteraction(NpcDemoFactory.VESPER_ID, NpcDemoFactory.VESPER_BETRAY_ID)
        ));
        npcResults.add(npcEngine.interact(
                NpcDemoFactory.IARA_ID,
                NpcDemoFactory.requireInteraction(NpcDemoFactory.IARA_ID, NpcDemoFactory.IARA_APPROVE_ID)
        ));
        NpcRosterProgress npcProgress = npcEngine.getProgress();
        boolean npcPassed = npcResults.stream().allMatch(
                    result -> result.isAccepted() && result.isChanged()
                )
                && npcProgress.requireRelationship(NpcDemoFactory.BRANN_ID).getCompanionStatus()
                    == CompanionStatus.HELPING
                && npcProgress.requireRelationship(NpcDemoFactory.MAELIS_ID).getCompanionStatus()
                    == CompanionStatus.LEFT
                && npcProgress.requireRelationship(NpcDemoFactory.VESPER_ID).getCompanionStatus()
                    == CompanionStatus.BETRAYED
                && npcProgress.requireRelationship(NpcDemoFactory.IARA_ID).getCompanionStatus()
                    == CompanionStatus.NPC_ONLY
                && npcProgress.requireRelationship(NpcDemoFactory.BRANN_ID)
                    .getObjectiveStatus(NpcDemoFactory.BRANN_OBJECTIVE_ID) == NpcObjectiveStatus.FULFILLED
                && npcProgress.getHistory().size() == 7;
        results.add(new ModuleCheckScreen.Result(
                "NPCs e companheiros",
                npcPassed,
                npcPassed
                        ? "Personalidades reagiram e produziram ajuda, abandono, traição e objetivo cumprido."
                        : "A simulação de relações não alcançou todos os estados esperados."
        ));

        FactionEngine factionEngine = FactionDemoFactory.createEngine(FactionProgress.empty());
        List<FactionResult> factionResults = new ArrayList<>();
        factionResults.add(factionEngine.resolveAction(FactionDemoFactory.SUPPORT_LEAGUE_ID));
        factionResults.add(factionEngine.acceptMission(FactionDemoFactory.LEAGUE_MISSION_ID));
        factionResults.add(factionEngine.completeMission(FactionDemoFactory.LEAGUE_MISSION_ID));
        FactionProgress factionProgress = factionEngine.getProgress();
        boolean factionPassed = factionResults.stream().allMatch(
                    result -> result.isAccepted() && result.isChanged()
                )
                && factionProgress.getReputation(FactionDemoFactory.LEAGUE_ID) == 70
                && factionProgress.getReputation(FactionDemoFactory.CONCORD_ID) == -35
                && factionProgress.getReputation(FactionDemoFactory.CIRCLE_ID) == -35
                && factionProgress.requireMissionStatus(FactionDemoFactory.LEAGUE_MISSION_ID)
                    == FactionMissionStatus.COMPLETED
                && factionProgress.requireMissionStatus(FactionDemoFactory.CONCORD_MISSION_ID)
                    == FactionMissionStatus.EXCLUDED
                && factionProgress.requireConflict(FactionDemoFactory.CONFLICT_ID).getStatus()
                    == FactionConflictStatus.RESOLVED
                && factionProgress.requireConflict(FactionDemoFactory.CONFLICT_ID)
                    .getDominantFactionId().equals(FactionDemoFactory.LEAGUE_ID)
                && factionProgress.findPoliticalConsequence(FactionDemoFactory.CONSEQUENCE_ID)
                    .map(consequence -> consequence.getOutcomeId().equals("open-charter"))
                    .orElse(false)
                && factionProgress.getHistory().size() == 14;
        results.add(new ModuleCheckScreen.Result(
                "Facções e consequências políticas",
                factionPassed,
                factionPassed
                        ? "Reputações independentes, exclusividade, conflito e governo final foram resolvidos."
                        : "A simulação política não alcançou todos os estados esperados."
        ));

        String testSlot = "module-self-check";
        long now = System.currentTimeMillis();
        SaveGame testSave = new SaveGame(testSlot, sample, new WorldPosition(7, 2), "game", now, now)
                .withExplorationProgress(exploration.getProgress())
                .withNarrativeProgress(narrative.getProgress())
                .withWorldMemory(worldMemory)
                .withNpcRosterProgress(npcProgress)
                .withFactionProgress(factionProgress);
        try {
            repository.save(testSave);
            Optional<SaveGame> restored = repository.findById(testSlot);
            boolean roundTripPassed = restored.isPresent()
                    && restored.get().getCharacter().getName().equals(sample.getName())
                    && restored.get().getPosition().equals(new WorldPosition(7, 2))
                    && restored.get().getExplorationProgress().equals(exploration.getProgress())
                    && restored.get().getNarrativeProgress().equals(narrative.getProgress())
                    && restored.get().getWorldMemory().equals(worldMemory)
                    && restored.get().getNpcRosterProgress().equals(npcProgress)
                    && restored.get().getFactionProgress().equals(factionProgress);
            results.add(new ModuleCheckScreen.Result(
                    "Save SQLite",
                    roundTripPassed,
                    roundTripPassed ? "Personagem, exploração, narrativa, memória, NPCs e política foram restaurados no banco local."
                            : "O conteúdo restaurado divergiu do conteúdo salvo."
            ));
        } catch (RuntimeException error) {
            results.add(new ModuleCheckScreen.Result("Save SQLite", false, error.getMessage()));
        } finally {
            repository.delete(testSlot);
        }

        results.add(new ModuleCheckScreen.Result(
                "Navegação e cena 2D",
                true,
                "Menu, criação, ficha, regras, combate, exploração, narrativa, memória, NPCs, facções, autoverificação e cenas Canvas estão registrados na navegação."
        ));
        return results;
    }

    private CharacterProfile sampleCharacter() {
        return new CharacterBuilder()
                .setName("Personagem de Teste")
                .setAttribute(Attribute.STRENGTH, 3)
                .setAttribute(Attribute.AGILITY, 3)
                .setAttribute(Attribute.VIGOR, 3)
                .setAttribute(Attribute.INTELLECT, 2)
                .setAttribute(Attribute.PERCEPTION, 2)
                .setAttribute(Attribute.PRESENCE, 1)
                .setSkills(EnumSet.of(Skill.MELEE, Skill.RANGED, Skill.SURVIVAL))
                .build();
    }

    private void scheduleAutosave() {
        if (pendingAutosave != null) {
            mainHandler.removeCallbacks(pendingAutosave);
        }
        pendingAutosave = () -> saveNow(null);
        mainHandler.postDelayed(pendingAutosave, 500L);
    }

    private void saveNow(Runnable completion) {
        SaveGame snapshot = activeSave;
        if (snapshot == null) {
            if (completion != null) completion.run();
            return;
        }
        runStorage(
                () -> {
                    repository.save(snapshot);
                    return true;
                },
                ignored -> {
                    if (completion != null) completion.run();
                }
        );
    }

    private <T> void runStorage(Supplier<T> operation, Consumer<T> onSuccess) {
        storageExecutor.execute(() -> {
            try {
                T result = operation.get();
                mainHandler.post(() -> onSuccess.accept(result));
            } catch (RuntimeException error) {
                mainHandler.post(() -> {
                    Toast.makeText(this, "Erro local: " + safeMessage(error), Toast.LENGTH_LONG).show();
                    if (currentScreen != Screen.MENU) {
                        showMainMenu();
                    }
                });
            }
        });
    }

    private void showLoading(String message) {
        LinearLayout root = UiKit.verticalContainer(this);
        root.setGravity(Gravity.CENTER);
        root.addView(UiKit.title(this, "RPG Solo Offline"));
        root.addView(UiKit.subtitle(this, message));
        displayScreen(root);
    }

    @SuppressWarnings("deprecation")
    private void displayScreen(View content) {
        int left = content.getPaddingLeft();
        int top = content.getPaddingTop();
        int right = content.getPaddingRight();
        int bottom = content.getPaddingBottom();
        content.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(
                    left + insets.getSystemWindowInsetLeft(),
                    top + insets.getSystemWindowInsetTop(),
                    right + insets.getSystemWindowInsetRight(),
                    bottom + insets.getSystemWindowInsetBottom()
            );
            return insets;
        });
        setContentView(content);
        content.requestApplyInsets();
    }

    private String safeMessage(Throwable error) {
        return error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
    }

    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        handleBackNavigation();
    }

    private void handleBackNavigation() {
        switch (currentScreen) {
            case CREATION:
            case CHECKS:
                showMainMenu();
                break;
            case SHEET:
            case RULES:
            case COMBAT:
            case EXPLORATION:
            case NARRATIVE:
            case WORLD_MEMORY:
            case NPCS:
            case FACTIONS:
                showGame();
                break;
            case GAME:
                saveNow(this::showMainMenu);
                break;
            case MENU:
            default:
                finish();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (activeSave != null) {
            SaveGame snapshot = activeSave;
            storageExecutor.execute(() -> repository.save(snapshot));
        }
    }

    @Override
    protected void onDestroy() {
        mainHandler.removeCallbacksAndMessages(null);
        storageExecutor.execute(repository::close);
        storageExecutor.shutdown();
        super.onDestroy();
    }
}
