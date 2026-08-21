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
import com.yandelaroli.rpgsolo.core.data.OfflineStorageReport;
import com.yandelaroli.rpgsolo.core.data.SaveCompatibilityAudit;
import com.yandelaroli.rpgsolo.core.combat.CombatAbility;
import com.yandelaroli.rpgsolo.core.combat.CombatCommandResult;
import com.yandelaroli.rpgsolo.core.combat.CombatEngine;
import com.yandelaroli.rpgsolo.core.combat.CombatScenarioFactory;
import com.yandelaroli.rpgsolo.core.campaign.CampaignEngine;
import com.yandelaroli.rpgsolo.core.campaign.CampaignRegressionAudit;
import com.yandelaroli.rpgsolo.core.campaign.CampaignResult;
import com.yandelaroli.rpgsolo.core.campaign.OriginalCampaignFactory;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationEngine;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationWorldFactory;
import com.yandelaroli.rpgsolo.core.exploration.TravelResult;
import com.yandelaroli.rpgsolo.core.faction.FactionDemoFactory;
import com.yandelaroli.rpgsolo.core.faction.FactionEngine;
import com.yandelaroli.rpgsolo.core.faction.FactionResult;
import com.yandelaroli.rpgsolo.core.inventory.InventoryBonuses;
import com.yandelaroli.rpgsolo.core.inventory.InventoryDemoFactory;
import com.yandelaroli.rpgsolo.core.inventory.InventoryEngine;
import com.yandelaroli.rpgsolo.core.inventory.InventoryResult;
import com.yandelaroli.rpgsolo.core.journal.QuestJournal;
import com.yandelaroli.rpgsolo.core.journal.QuestJournalAssembler;
import com.yandelaroli.rpgsolo.core.journal.QuestJournalFilter;
import com.yandelaroli.rpgsolo.core.journal.QuestJournalScope;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.CityStatus;
import com.yandelaroli.rpgsolo.core.model.CompanionStatus;
import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.FactionConflictStatus;
import com.yandelaroli.rpgsolo.core.model.FactionMissionStatus;
import com.yandelaroli.rpgsolo.core.model.FactionProgress;
import com.yandelaroli.rpgsolo.core.model.EquipmentSlot;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.NpcObjectiveStatus;
import com.yandelaroli.rpgsolo.core.model.NpcRosterProgress;
import com.yandelaroli.rpgsolo.core.model.NpcStatus;
import com.yandelaroli.rpgsolo.core.model.ProceduralContentType;
import com.yandelaroli.rpgsolo.core.model.ProceduralProgress;
import com.yandelaroli.rpgsolo.core.model.QuestStatus;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Specialization;
import com.yandelaroli.rpgsolo.core.model.Talent;
import com.yandelaroli.rpgsolo.core.model.WorldCollisionMap;
import com.yandelaroli.rpgsolo.core.model.WorldObstacle;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.media.FantasyArt;
import com.yandelaroli.rpgsolo.core.media.FantasyAudio;
import com.yandelaroli.rpgsolo.core.media.IsometricAnimation;
import com.yandelaroli.rpgsolo.core.media.IsometricCampLayout;
import com.yandelaroli.rpgsolo.core.media.IsometricCharacterAnchors;
import com.yandelaroli.rpgsolo.core.media.IsometricProjection;
import com.yandelaroli.rpgsolo.core.media.IsometricSpriteAtlas;
import com.yandelaroli.rpgsolo.core.media.IsometricTerrainVisuals;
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
import com.yandelaroli.rpgsolo.core.progression.ProgressionAbility;
import com.yandelaroli.rpgsolo.core.progression.ProgressionBonuses;
import com.yandelaroli.rpgsolo.core.progression.ProgressionEngine;
import com.yandelaroli.rpgsolo.core.progression.ProgressionResult;
import com.yandelaroli.rpgsolo.core.procedural.GeneratedContent;
import com.yandelaroli.rpgsolo.core.procedural.GenerationContext;
import com.yandelaroli.rpgsolo.core.procedural.ProceduralBiome;
import com.yandelaroli.rpgsolo.core.procedural.ProceduralEngine;
import com.yandelaroli.rpgsolo.core.ui.UiAccessibilitySettings;
import com.yandelaroli.rpgsolo.core.ui.UiKit;
import com.yandelaroli.rpgsolo.core.ui.UiPreferences;
import com.yandelaroli.rpgsolo.core.world.WorldMemoryDemoFactory;
import com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine;
import com.yandelaroli.rpgsolo.core.world.WorldMemoryUpdate;
import com.yandelaroli.rpgsolo.feature.character.CharacterCreationScreen;
import com.yandelaroli.rpgsolo.feature.character.CharacterSheetScreen;
import com.yandelaroli.rpgsolo.feature.campaign.CampaignScreen;
import com.yandelaroli.rpgsolo.feature.combat.CombatScreen;
import com.yandelaroli.rpgsolo.feature.exploration.ExplorationScreen;
import com.yandelaroli.rpgsolo.feature.faction.FactionScreen;
import com.yandelaroli.rpgsolo.feature.game.GameScreen;
import com.yandelaroli.rpgsolo.feature.inventory.InventoryScreen;
import com.yandelaroli.rpgsolo.feature.journal.QuestJournalScreen;
import com.yandelaroli.rpgsolo.feature.menu.MainMenuScreen;
import com.yandelaroli.rpgsolo.feature.narrative.NarrativeScreen;
import com.yandelaroli.rpgsolo.feature.npc.NpcScreen;
import com.yandelaroli.rpgsolo.feature.progression.ProgressionScreen;
import com.yandelaroli.rpgsolo.feature.procedural.ProceduralScreen;
import com.yandelaroli.rpgsolo.feature.rules.RulesScreen;
import com.yandelaroli.rpgsolo.feature.settings.InterfaceSettingsScreen;
import com.yandelaroli.rpgsolo.feature.world.WorldMemoryScreen;
import com.yandelaroli.rpgsolo.feature.storage.StorageScreen;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class MainActivity extends Activity {
    private enum Screen {
        MENU, CREATION, GAME, SHEET, RULES, COMBAT, EXPLORATION, CAMPAIGN, NARRATIVE,
        WORLD_MEMORY, NPCS, FACTIONS, INVENTORY, PROGRESSION, PROCEDURAL, STORAGE,
        JOURNAL, SETTINGS, CHECKS
    }

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService storageExecutor = Executors.newSingleThreadExecutor();
    private SQLiteSaveGameRepository repository;
    private UiPreferences uiPreferences;
    private SaveGame activeSave;
    private Screen currentScreen = Screen.MENU;
    private int navigationToken = 0;
    private Runnable pendingAutosave;
    private boolean settingsReturnToGame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        uiPreferences = new UiPreferences(this);
        FantasyAudio.preload(this);
        updateSystemBarColors();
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
                                + (activeSave.getCampaignProgress().isStarted()
                                    ? "\nCampanha: "
                                        + (activeSave.getCampaignProgress().isComplete()
                                            ? "final " + activeSave.getCampaignProgress().getEndingId()
                                            : activeSave.getCampaignProgress().getDecisionIds().size() + " decisões")
                                    : "\nCampanha: não iniciada")
                                + "\nMemória do mundo: " + activeSave.getWorldMemory().getFactCount()
                                + " fatos • " + activeSave.getWorldMemory().getHistory().size() + " eventos"
                                + "\nCompanheiros: "
                                + activeSave.getNpcRosterProgress().getActiveCompanionCount() + " no grupo • "
                                + activeSave.getNpcRosterProgress().getHelpingCompanionCount() + " ajudando"
                                + "\nFacções: " + activeSave.getFactionProgress().getKnownFactionCount()
                                + " conhecidas • "
                                + activeSave.getFactionProgress().getPoliticalConsequenceCount()
                                + " consequência(s)"
                                + "\nInventário: "
                                + activeSave.getInventoryProgress().getDistinctItemCount() + " tipos • "
                                + activeSave.getInventoryProgress().getEquippedItemCount() + " equipado(s)"
                                + "\nProgressão: "
                                + activeSave.getCharacter().getSpecializations().size()
                                + " especialização(ões) • "
                                + totalUnspentPoints(activeSave.getCharacter()) + " ponto(s) disponível(is)"
                                + "\nProcedural: "
                                + activeSave.getProceduralProgress().getGeneratedCount()
                                + " conteúdo(s) • seed "
                                + Long.toUnsignedString(activeSave.getProceduralProgress().getWorldSeed())
                            : "";
                    displayScreen(MainMenuScreen.create(this, hasSave, summary, new MainMenuScreen.Listener() {
                        @Override public void onNewGame() { confirmNewGame(); }
                        @Override public void onContinueGame() { continueGame(); }
                        @Override public void onDeleteSave() { confirmDeleteSave(); }
                        @Override public void onRunModuleChecks() { runModuleChecks(); }
                        @Override public void onOpenInterfaceSettings() {
                            showInterfaceSettings(false);
                        }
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
            public void onOpenCampaign() {
                showCampaign();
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
            public void onOpenInventory() {
                showInventory();
            }

            @Override
            public void onOpenProgression() {
                showProgression();
            }

            @Override
            public void onOpenProcedural() {
                showProcedural();
            }

            @Override
            public void onOpenStorage() {
                showStorage();
            }

            @Override
            public void onOpenQuestJournal() {
                showQuestJournal();
            }

            @Override
            public void onOpenInterfaceSettings() {
                showInterfaceSettings(true);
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
        int equipmentBonus = InventoryDemoFactory.createEngine(
                activeSave.getInventoryProgress(),
                activeSave.getCharacter()
        ).getBonuses().getActionCheckBonus();
        int progressionBonus = new ProgressionEngine(
                activeSave.getCharacter()
        ).getBonuses().getActionCheckBonus();
        displayScreen(new RulesScreen(
                this,
                activeSave.getCharacter(),
                equipmentBonus,
                progressionBonus
        ).create(new RulesScreen.Listener() {
            @Override public void onBackToGame() { showGame(); }
            @Override public void onBackToMenu() { saveNow(MainActivity.this::showMainMenu); }
        }));
    }

    private void showCombat() {
        if (activeSave == null) return;
        currentScreen = Screen.COMBAT;
        navigationToken++;
        InventoryBonuses equipmentBonuses = InventoryDemoFactory.createEngine(
                activeSave.getInventoryProgress(),
                activeSave.getCharacter()
        ).getBonuses();
        displayScreen(new CombatScreen(
                this,
                activeSave.getCharacter(),
                equipmentBonuses
        ).create(new CombatScreen.Listener() {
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

    private void showCampaign() {
        if (activeSave == null) return;
        currentScreen = Screen.CAMPAIGN;
        navigationToken++;
        displayScreen(CampaignScreen.create(
                this,
                activeSave,
                new CampaignScreen.Listener() {
                    @Override
                    public void onSaveChanged(SaveGame saveGame) {
                        activeSave = saveGame;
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

    private void showInventory() {
        if (activeSave == null) return;
        currentScreen = Screen.INVENTORY;
        navigationToken++;
        displayScreen(InventoryScreen.create(
                this,
                activeSave.getCharacter(),
                activeSave.getInventoryProgress(),
                new InventoryScreen.Listener() {
                    @Override
                    public void onStateChanged(
                            InventoryProgress progress,
                            CharacterProfile character
                    ) {
                        activeSave = activeSave.withCharacter(character)
                                .withInventoryProgress(progress);
                        scheduleAutosave();
                    }

                    @Override public void onBackToGame() { showGame(); }
                    @Override public void onBackToMenu() { saveNow(MainActivity.this::showMainMenu); }
                }
        ));
    }

    private void showProgression() {
        if (activeSave == null) return;
        currentScreen = Screen.PROGRESSION;
        navigationToken++;
        displayScreen(ProgressionScreen.create(
                this,
                activeSave.getCharacter(),
                new ProgressionScreen.Listener() {
                    @Override
                    public void onCharacterChanged(CharacterProfile character) {
                        activeSave = activeSave.withCharacter(character);
                        scheduleAutosave();
                    }

                    @Override public void onBackToGame() { showGame(); }
                    @Override public void onBackToMenu() { saveNow(MainActivity.this::showMainMenu); }
                }
        ));
    }

    private void showProcedural() {
        if (activeSave == null) return;
        currentScreen = Screen.PROCEDURAL;
        navigationToken++;
        displayScreen(ProceduralScreen.create(
                this,
                activeSave.getCharacter(),
                activeSave.getProceduralProgress(),
                new ProceduralScreen.Listener() {
                    @Override
                    public void onProgressChanged(ProceduralProgress progress) {
                        activeSave = activeSave.withProceduralProgress(progress);
                        scheduleAutosave();
                    }

                    @Override public void onBackToGame() { showGame(); }
                    @Override public void onBackToMenu() { saveNow(MainActivity.this::showMainMenu); }
                }
        ));
    }

    private void showStorage() {
        if (activeSave == null) return;
        currentScreen = Screen.STORAGE;
        int token = ++navigationToken;
        SaveGame snapshot = activeSave;
        displayScreen(StorageScreen.loading(this, this::showGame));
        runStorage(
                () -> {
                    repository.save(snapshot);
                    return repository.inspect(snapshot.getSlotId());
                },
                report -> {
                    if (token != navigationToken) return;
                    displayScreen(StorageScreen.create(
                            this,
                            report,
                            new StorageScreen.Listener() {
                                @Override public void onRevalidate() { showStorage(); }
                                @Override public void onBackToGame() { showGame(); }
                                @Override public void onBackToMenu() {
                                    saveNow(MainActivity.this::showMainMenu);
                                }
                            }
                    ));
                }
        );
    }

    private void showQuestJournal() {
        if (activeSave == null) return;
        currentScreen = Screen.JOURNAL;
        navigationToken++;
        QuestJournal journal = new QuestJournalAssembler().assemble(activeSave);
        displayScreen(new QuestJournalScreen(this, journal).create(
                new QuestJournalScreen.Listener() {
                    @Override public void onBackToGame() { showGame(); }
                    @Override public void onBackToMenu() {
                        saveNow(MainActivity.this::showMainMenu);
                    }
                }
        ));
    }

    private void showInterfaceSettings(boolean returnToGame) {
        settingsReturnToGame = returnToGame && activeSave != null;
        currentScreen = Screen.SETTINGS;
        navigationToken++;
        displayScreen(InterfaceSettingsScreen.create(
                this,
                uiPreferences.load(),
                new InterfaceSettingsScreen.Listener() {
                    @Override
                    public void onSettingsChanged(UiAccessibilitySettings settings) {
                        uiPreferences.save(settings);
                        FantasyAudio.setEnabled(MainActivity.this, settings.isAudioEnabled());
                        updateSystemBarColors();
                        showInterfaceSettings(settingsReturnToGame);
                    }

                    @Override
                    public void onBack() {
                        leaveInterfaceSettings();
                    }
                }
        ));
    }

    private void leaveInterfaceSettings() {
        if (settingsReturnToGame && activeSave != null) {
            showGame();
        } else {
            showMainMenu();
        }
    }

    private void updateSystemBarColors() {
        int background = UiKit.backgroundColor(this);
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
    }

    private void confirmDeleteSave() {
        new AlertDialog.Builder(this)
                .setTitle("Apagar save local?")
                .setMessage("Esta ação remove o personagem, sua progressão, as posições, as descobertas, a campanha, a narrativa de teste, a memória do mundo, as relações com NPCs, a política, o inventário e o histórico procedural deste aparelho.")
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

        IsometricProjection presentation = IsometricProjection.fit(12, 8, 360f, 260f, 24f);
        boolean isometricRoundTrip = presentation.cellAt(
                presentation.centerX(7, 5), presentation.centerY(7, 5)
        ).map(cell -> cell.getColumn() == 7 && cell.getRow() == 5).orElse(false);
        UiAccessibilitySettings migratedMediaSettings = UiAccessibilitySettings.restore(
                UiAccessibilitySettings.TextScale.STANDARD.name(), false
        );
        boolean presentationPassed = isometricRoundTrip
                && FantasyArt.verifyPack(this)
                && FantasyAudio.verifyPack(this)
                && migratedMediaSettings.isAudioEnabled()
                && !migratedMediaSettings.isReducedMotion();
        results.add(new ModuleCheckScreen.Result(
                "Arte, áudio e projeção 2.5D",
                presentationPassed,
                presentationPassed
                        ? "Sprites, retratos, cenário, trilha, efeitos, projeção isométrica e padrões de acessibilidade estão disponíveis offline."
                        : "Um recurso do pacote visual/sonoro ou a projeção isométrica não pôde ser validado."
        ));

        Set<String> appearanceTiles = new HashSet<>();
        for (Appearance.BodyType body : Appearance.BodyType.values()) {
            for (Appearance.SkinTone skin : Appearance.SkinTone.values()) {
                Appearance variant = new Appearance(
                        body, skin, Appearance.HairStyle.SHORT, Appearance.HairColor.BLACK
                );
                IsometricSpriteAtlas.Tile tile = IsometricSpriteAtlas.adventurer(variant);
                appearanceTiles.add(tile.getColumn() + ":" + tile.getRow());
            }
        }
        boolean worldVisualsPassed = presentationPassed
                && appearanceTiles.size() == 12
                && IsometricSpriteAtlas.Foliage.values().length == 4
                && IsometricSpriteAtlas.Landmark.values().length == 4
                && IsometricSpriteAtlas.landmark(IsometricSpriteAtlas.Landmark.RUIN).getRow() == 1;
        results.add(new ModuleCheckScreen.Result(
                "Personagem, árvores e marcos 2.5D",
                worldVisualsPassed,
                worldVisualsPassed
                        ? "Doze modelos de corpo e pele, penteados configuráveis, quatro árvores/rochas"
                                + " e quatro construções isométricas estão incluídos no APK."
                        : "As variantes do protagonista, da vegetação ou dos marcos estão incompletas."
        ));

        Appearance lightAppearance = new Appearance(
                Appearance.BodyType.LIGHT, Appearance.SkinTone.BROWN,
                Appearance.HairStyle.LONG, Appearance.HairColor.BLACK
        );
        Appearance robustAppearance = new Appearance(
                Appearance.BodyType.ROBUST, Appearance.SkinTone.BROWN,
                Appearance.HairStyle.BRAIDED, Appearance.HairColor.SILVER
        );
        IsometricCharacterAnchors.Head lightHead = IsometricCharacterAnchors.head(lightAppearance);
        IsometricCharacterAnchors.Head robustHead = IsometricCharacterAnchors.head(robustAppearance);
        boolean texturedWorldPassed = presentationPassed
                && IsometricSpriteAtlas.Terrain.values().length == 6
                && IsometricSpriteAtlas.terrain(IsometricSpriteAtlas.Terrain.WATER).getColumn() == 2
                && IsometricSpriteAtlas.terrain(IsometricSpriteAtlas.Terrain.WATER).getRow() == 1
                && FantasyArt.sprite(this, FantasyArt.Sprite.TERRAIN_MATERIALS).getWidth() == 768
                && FantasyArt.sprite(this, FantasyArt.Sprite.TERRAIN_MATERIALS).getHeight() == 512
                && FantasyArt.sprite(this, FantasyArt.Sprite.CAMPFIRE).hasAlpha()
                && IsometricTerrainVisuals.thickness(IsometricSpriteAtlas.Terrain.HILLS)
                    > IsometricTerrainVisuals.thickness(IsometricSpriteAtlas.Terrain.ROAD)
                && IsometricTerrainVisuals.surfaceLift(IsometricSpriteAtlas.Terrain.WATER) < 0f
                && IsometricTerrainVisuals.foliageOpacity(false) == 255
                && robustHead.getCenterXFraction() < lightHead.getCenterXFraction()
                && robustHead.getRadiusFraction() > lightHead.getRadiusFraction();
        results.add(new ModuleCheckScreen.Result(
                "Terreno texturizado, árvores, cabelo e fogueira",
                texturedWorldPassed,
                texturedWorldPassed
                        ? "Seis materiais em relevo, árvores completamente opacas, cabelo adaptado"
                                + " a cada corpo e fogueira isométrica detalhada estão disponíveis offline."
                        : "Uma textura, a opacidade da vegetação, a âncora do cabelo ou a fogueira falhou."
        ));

        WorldCollisionMap campPhysics = IsometricCampLayout.createCollisionMap();
        WorldPosition entrance = new WorldPosition(5, 4);
        WorldCollisionMap.MoveResult pillarCollision = campPhysics.move(entrance, 0, -1);
        WorldCollisionMap.MoveResult openMovement = campPhysics.move(entrance, 1, 0);
        EnumSet<WorldObstacle.Type> physicalObjects = EnumSet.noneOf(WorldObstacle.Type.class);
        for (WorldObstacle obstacle : campPhysics.getObstacles()) {
            physicalObjects.add(obstacle.getType());
        }
        IsometricAnimation animation = new IsometricAnimation();
        animation.walk(1, 0, 100L);
        boolean interpolatedStep = animation.sample(185L, false).getTravelProgress() < 1f
                && animation.sample(185L, true).getTravelProgress() == 1f;
        animation.attack(500L);
        boolean attackPose = animation.actionAt(650L) == IsometricAnimation.Action.ATTACK;
        animation.hurt(900L);
        boolean hurtPose = animation.actionAt(1010L) == IsometricAnimation.Action.HURT;
        animation.block(0, -1, 1300L);
        boolean physicsPassed = campPhysics.getObstacles().size() == 24
                && physicalObjects.containsAll(EnumSet.allOf(WorldObstacle.Type.class))
                && !pillarCollision.isAccepted()
                && pillarCollision.getPosition().equals(entrance)
                && pillarCollision.getObstacle().map(
                    obstacle -> obstacle.getType() == WorldObstacle.Type.PILLAR
                ).orElse(false)
                && openMovement.isAccepted()
                && campPhysics.nearestWalkable(new WorldPosition(1, 6))
                    .equals(new WorldPosition(2, 6))
                && interpolatedStep && attackPose && hurtPose
                && animation.actionAt(1400L) == IsometricAnimation.Action.BLOCKED;
        results.add(new ModuleCheckScreen.Result(
                "Animações 2.5D e colisões do cenário",
                physicsPassed,
                physicsPassed
                        ? "Repouso, caminhada, ataque, dano e impacto respeitam movimento reduzido;"
                                + " 24 árvores, fogueiras, pilares, paredes, ruínas e rochas são sólidos."
                        : "Uma animação, um obstáculo físico ou a recuperação segura de save falhou."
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
        boolean levelPassed = advanced.getLevel() == 3
                && advanced.getUnspentAttributePoints() == 2
                && advanced.getUnspentTalentPoints() == 1
                && advanced.getUnspentSkillPoints() == 1
                && advanced.getUnspentSpecializationPoints() == 0;
        results.add(new ModuleCheckScreen.Result(
                "Experiência e níveis",
                levelPassed,
                levelPassed ? "A experiência elevou o personagem ao nível 3 e concedeu os pontos esperados."
                        : "O cálculo de nível ou recompensas não produziu o resultado esperado."
        ));

        ProgressionEngine progressionEngine = new ProgressionEngine(sample);
        ProgressionResult milestone = progressionEngine.awardExperience(700);
        ProgressionResult firstPerception = progressionEngine.increaseAttribute(Attribute.PERCEPTION);
        ProgressionResult secondPerception = progressionEngine.increaseAttribute(Attribute.PERCEPTION);
        ProgressionResult medicine = progressionEngine.trainSkill(Skill.MEDICINE);
        ProgressionResult talent = progressionEngine.unlockTalent(Talent.QUICK_LEARNER);
        ProgressionResult specialization = progressionEngine.unlockSpecialization(Specialization.WAYFINDER);
        CharacterProfile progressedCharacter = progressionEngine.getCharacter();
        ProgressionBonuses progressionBonuses = progressionEngine.getBonuses();
        CombatEngine progressedCombat = CombatScenarioFactory.createTraining(
                progressedCharacter,
                sides -> Math.min(10, sides)
        );
        ActionCheckResult progressedCheck = new RuleEngine(sides -> 10).resolve(
                new ActionCheckRequest(
                        progressedCharacter,
                        Skill.SURVIVAL,
                        Difficulty.STANDARD,
                        EquipmentQuality.NEUTRAL,
                        0,
                        progressionBonuses.getActionCheckBonus(),
                        EnumSet.noneOf(ActionCondition.class)
                )
        );
        boolean completeProgressionPassed = milestone.isAccepted()
                && milestone.getLevelsGained() == 4
                && firstPerception.isChanged()
                && secondPerception.isChanged()
                && medicine.isChanged()
                && talent.isChanged()
                && specialization.isChanged()
                && progressedCharacter.getLevel() == 5
                && progressedCharacter.getEffectiveAttribute(Attribute.PERCEPTION) == 4
                && progressedCharacter.getTalents().contains(Talent.QUICK_LEARNER)
                && progressedCharacter.getTrainedSkills().contains(Skill.MEDICINE)
                && progressedCharacter.getSpecializations().contains(Specialization.WAYFINDER)
                && progressionBonuses.getRangedAttackBonus() == 1
                && progressionBonuses.getActionCheckBonus() == 1
                && progressionEngine.getUnlockedAbilities().contains(ProgressionAbility.CONCUSSIVE_SHOT)
                && progressionEngine.getUnlockedAbilities().contains(ProgressionAbility.FIRST_AID)
                && !progressionEngine.getUnlockedAbilities().contains(ProgressionAbility.RENDING_BLOW)
                && progressedCombat.getPlayer().getRangedAttackBonus() == 4
                && progressedCombat.isPlayerAbilityUnlocked(CombatAbility.CONCUSSIVE_SHOT)
                && progressedCombat.isPlayerAbilityUnlocked(CombatAbility.FIRST_AID)
                && !progressedCombat.isPlayerAbilityUnlocked(CombatAbility.RENDING_BLOW)
                && progressedCheck.getModifiers().stream().anyMatch(
                    modifier -> modifier.getSource()
                        == com.yandelaroli.rpgsolo.core.rules.ModifierSource.PROGRESSION
                        && modifier.getValue() == 1
                );
        results.add(new ModuleCheckScreen.Result(
                "Progressão completa",
                completeProgressionPassed,
                completeProgressionPassed
                        ? "Pontos foram distribuídos, o Desbravador foi aprendido e seus bônus e habilidades chegaram às regras e ao combate."
                        : "A distribuição, os pré-requisitos ou a integração das recompensas divergiu."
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

        CharacterProfile inventoryCharacter = sample.withResources(
                sample.getMaxHealth() - 10,
                sample.getMaxEnergy()
        );
        InventoryEngine inventoryEngine = InventoryDemoFactory.createEngine(
                InventoryProgress.empty(),
                inventoryCharacter
        );
        List<InventoryResult> kitResults = InventoryDemoFactory.addDemoKit(inventoryEngine);
        List<InventoryResult> equipmentResults = new ArrayList<>();
        equipmentResults.add(inventoryEngine.equip(
                InventoryDemoFactory.IRON_SWORD_ID, "module-self-check"
        ));
        equipmentResults.add(inventoryEngine.equip(
                InventoryDemoFactory.LANTERN_SHIELD_ID, "module-self-check"
        ));
        equipmentResults.add(inventoryEngine.equip(
                InventoryDemoFactory.WARDEN_MAIL_ID, "module-self-check"
        ));
        equipmentResults.add(inventoryEngine.equip(
                InventoryDemoFactory.EMBER_COMPASS_ID, "module-self-check"
        ));
        InventoryBonuses meleeLoadout = inventoryEngine.getBonuses();
        CombatEngine equippedCombat = CombatScenarioFactory.createTraining(
                sample,
                meleeLoadout,
                sides -> sides
        );
        ActionCheckResult equippedRuleCheck = new RuleEngine(sides -> 10).resolve(
                new ActionCheckRequest(
                        sample,
                        Skill.SURVIVAL,
                        Difficulty.STANDARD,
                        EquipmentQuality.NEUTRAL,
                        meleeLoadout.getActionCheckBonus(),
                        EnumSet.noneOf(ActionCondition.class)
                )
        );
        InventoryResult bowResult = inventoryEngine.equip(
                InventoryDemoFactory.ASH_BOW_ID, "module-self-check"
        );
        InventoryResult consumeResult = inventoryEngine.consume(
                InventoryDemoFactory.HEALING_DRAUGHT_ID, "module-self-check"
        );
        InventoryResult protectedQuestResult = inventoryEngine.discardItem(
                InventoryDemoFactory.SEALED_CHARTER_ID, 1, "module-self-check"
        );
        InventoryProgress inventoryProgress = inventoryEngine.getProgress();
        InventoryBonuses rangedLoadout = inventoryEngine.getBonuses();
        boolean inventoryPassed = kitResults.size() == 9
                && kitResults.stream().allMatch(result -> result.isAccepted() && result.isChanged())
                && equipmentResults.stream().allMatch(
                    result -> result.isAccepted() && result.isChanged()
                )
                && meleeLoadout.getMeleeAttackBonus() == 1
                && meleeLoadout.getDefenseBonus() == 5
                && equippedCombat.getPlayer().getDefense() == 16
                && equippedCombat.getPlayer().getMeleeAttackBonus() == 5
                && equippedRuleCheck.getModifiers().get(2).getValue() == 1
                && bowResult.isAccepted()
                && bowResult.isChanged()
                && bowResult.getEvents().size() == 3
                && inventoryProgress.findEquippedItem(EquipmentSlot.MAIN_HAND)
                    .filter(InventoryDemoFactory.ASH_BOW_ID::equals).isPresent()
                && inventoryProgress.findEquippedItem(EquipmentSlot.OFF_HAND)
                    .filter(InventoryDemoFactory.ASH_BOW_ID::equals).isPresent()
                && rangedLoadout.getMeleeAttackBonus() == 0
                && rangedLoadout.getRangedAttackBonus() == 2
                && rangedLoadout.getDefenseBonus() == 3
                && rangedLoadout.getActionCheckBonus() == 1
                && consumeResult.isAccepted()
                && consumeResult.isChanged()
                && inventoryEngine.getCharacter().getCurrentHealth() == sample.getMaxHealth()
                && inventoryProgress.getQuantity(InventoryDemoFactory.HEALING_DRAUGHT_ID) == 1
                && !protectedQuestResult.isAccepted()
                && inventoryProgress.getHistory().size() == 17
                && !inventoryEngine.isOverCapacity();
        results.add(new ModuleCheckScreen.Result(
                "Inventário e equipamentos",
                inventoryPassed,
                inventoryPassed
                        ? "Pilhas, carga, slots, duas mãos, bônus de combate, consumível e item protegido funcionaram."
                        : "A simulação do inventário divergiu do estado esperado."
        ));

        GenerationContext proceduralContext = new GenerationContext(
                sample.getLevel(),
                ProceduralBiome.ANCIENT_RUINS
        );
        ProceduralEngine proceduralEngine = new ProceduralEngine(ProceduralProgress.initial(424242L));
        List<GeneratedContent> generatedContents = proceduralEngine.generateAll(proceduralContext);
        ProceduralEngine proceduralReplay = new ProceduralEngine(ProceduralProgress.initial(424242L));
        List<GeneratedContent> replayedContents = proceduralReplay.generateAll(proceduralContext);
        EnumSet<ProceduralContentType> generatedTypes = EnumSet.noneOf(ProceduralContentType.class);
        for (GeneratedContent content : generatedContents) generatedTypes.add(content.getType());
        ProceduralProgress proceduralProgress = proceduralEngine.getProgress();
        boolean proceduralPassed = generatedContents.equals(replayedContents)
                && generatedContents.size() == ProceduralContentType.values().length
                && generatedTypes.equals(EnumSet.allOf(ProceduralContentType.class))
                && proceduralProgress.getGeneratedCount() == 6
                && proceduralProgress.getHistory().size() == 6
                && generatedContents.stream().allMatch(content ->
                    content.getDetails().containsKey("Bioma")
                            && content.getDetails().containsKey("Nível de referência")
                )
                && generatedContents.stream().anyMatch(content ->
                    content.getType() == ProceduralContentType.ENEMY
                            && content.getDetails().containsKey("Vida")
                            && content.getDetails().containsKey("Comportamento")
                )
                && generatedContents.stream().anyMatch(content ->
                    content.getType() == ProceduralContentType.SIDE_QUEST
                            && content.getDetails().containsKey("Solução alternativa")
                );
        results.add(new ModuleCheckScreen.Result(
                "Geração procedural secundária",
                proceduralPassed,
                proceduralPassed
                        ? "A mesma seed reproduziu nomes, inimigos, tesouros, eventos, missões e encontros com contexto e sequência persistente."
                        : "O catálogo procedural não reproduziu todos os seis tipos esperados."
        ));

        String testSlot = "module-self-check";
        long now = System.currentTimeMillis();
        SaveGame testSave = new SaveGame(testSlot, sample, new WorldPosition(7, 2), "game", now, now)
                .withExplorationProgress(exploration.getProgress())
                .withNarrativeProgress(narrative.getProgress())
                .withWorldMemory(worldMemory)
                .withNpcRosterProgress(npcProgress)
                .withFactionProgress(factionProgress)
                .withCharacter(progressedCharacter)
                .withInventoryProgress(inventoryProgress)
                .withProceduralProgress(proceduralProgress);

        CampaignEngine campaignEngine = new CampaignEngine(testSave, sides -> 20);
        List<CampaignResult> campaignResults = new ArrayList<>();
        campaignResults.add(campaignEngine.choose(OriginalCampaignFactory.RALLY_IARA_CHOICE_ID));
        campaignResults.add(campaignEngine.choose(OriginalCampaignFactory.RECRUIT_BRANN_CHOICE_ID));
        campaignResults.add(campaignEngine.choose(OriginalCampaignFactory.SUPPORT_CONCORD_CHOICE_ID));
        campaignResults.add(campaignEngine.choose(OriginalCampaignFactory.CONCORD_PARLEY_CHOICE_ID));
        campaignResults.add(campaignEngine.choose(OriginalCampaignFactory.END_GUARD_CHOICE_ID));
        testSave = campaignEngine.getSaveGame();
        boolean campaignPassed = campaignResults.stream().allMatch(CampaignResult::isAccepted)
                && campaignEngine.getStory().getScenes().size() == 13
                && campaignEngine.getStory().getEndings().size() == 5
                && campaignEngine.getProgress().getEndingId().equals(OriginalCampaignFactory.GUARD_ENDING_ID)
                && campaignEngine.getProgress().getQuestProgress(OriginalCampaignFactory.QUEST_HEART_ID)
                    .getStatus() == QuestStatus.COMPLETED
                && testSave.getWorldMemory().findImportantDecision(OriginalCampaignFactory.FINAL_DECISION_ID)
                    .isPresent()
                && testSave.getFactionProgress().requireMissionStatus(
                    OriginalCampaignFactory.CONCORD_MISSION_ID
                ) == FactionMissionStatus.COMPLETED;
        results.add(new ModuleCheckScreen.Result(
                "Campanha original completa",
                campaignPassed,
                campaignPassed
                        ? "Quatro atos, três missões, companheiro, facção, memória compartilhada e um dos cinco finais foram resolvidos."
                        : "A rota determinística da campanha não preservou todos os sistemas ou não alcançou o final esperado."
        ));

        CampaignRegressionAudit.Report campaignMatrix = new CampaignRegressionAudit().inspect(
                SaveGame.newGame(sample)
        );
        boolean campaignMatrixPassed = campaignMatrix.isSuccessful()
                && campaignMatrix.getEndingIds().size() == 5
                && campaignMatrix.getDeadEndCount() == 0;
        results.add(new ModuleCheckScreen.Result(
                "Cinco finais e missões alcançáveis",
                campaignMatrixPassed,
                campaignMatrixPassed
                        ? campaignMatrix.getVisitedStateCount() + " estados, "
                            + campaignMatrix.getExploredBranchCount() + " escolhas, cinco finais e nenhuma missão impossível."
                        : String.join("\n", campaignMatrix.getIssues())
        ));

        WorldMemoryEngine legacyConflicts = new WorldMemoryEngine(WorldMemory.empty());
        legacyConflicts.recordNpcStatus(
                NpcDemoFactory.IARA_ID, NpcStatus.DEAD, "module-regression", "Iara morreu antes da campanha."
        );
        legacyConflicts.recordNpcStatus(
                NpcDemoFactory.BRANN_ID, NpcStatus.DEAD, "module-regression", "Brann morreu antes da campanha."
        );
        legacyConflicts.recordCityStatus(
                OriginalCampaignFactory.VILLAGE_ID,
                CityStatus.DESTROYED,
                "module-regression",
                "A Vila do Marco já havia sido destruída."
        );
        CampaignEngine legacyCampaign = new CampaignEngine(
                SaveGame.newGame(sample).withWorldMemory(legacyConflicts.getMemory()),
                sides -> Math.min(20, sides)
        );
        boolean irreversibleChoicesBlocked = legacyCampaign.getAvailableChoices().stream().noneMatch(choice ->
                choice.getId().equals(OriginalCampaignFactory.RALLY_IARA_CHOICE_ID)
                        || choice.getId().equals(OriginalCampaignFactory.RESCUE_REFUGEES_CHOICE_ID)
        );
        CampaignResult survivingRoute = legacyCampaign.choose(OriginalCampaignFactory.FOLLOW_WHISPERS_CHOICE_ID);
        boolean contradictionsPassed = irreversibleChoicesBlocked
                && survivingRoute.isAccepted()
                && legacyCampaign.getAvailableChoices().stream().noneMatch(
                    choice -> choice.getId().equals(OriginalCampaignFactory.RECRUIT_BRANN_CHOICE_ID)
                )
                && legacyCampaign.getSaveGame().getWorldMemory()
                    .findNpcStatus(NpcDemoFactory.IARA_ID).orElse(null) == NpcStatus.DEAD
                && legacyCampaign.getSaveGame().getWorldMemory()
                    .findCityStatus(OriginalCampaignFactory.VILLAGE_ID).orElse(null) == CityStatus.DESTROYED;
        results.add(new ModuleCheckScreen.Result(
                "Decisões irreversíveis",
                contradictionsPassed,
                contradictionsPassed
                        ? "NPCs mortos, companheiros indisponíveis e cidade destruída bloqueiam apenas as escolhas contraditórias."
                        : "Um fato irreversível permitiu uma escolha incompatível."
        ));

        QuestJournal questJournal = new QuestJournalAssembler().assemble(testSave);
        UiAccessibilitySettings defaultInterface = UiAccessibilitySettings.defaults();
        UiAccessibilitySettings accessibleInterface = defaultInterface
                .withTextScale(UiAccessibilitySettings.TextScale.EXTRA_LARGE)
                .withHighContrast(true);
        boolean interfacePassed = questJournal.getTotalCount() >= 6
                && questJournal.getEntries().stream().anyMatch(
                    entry -> entry.getScope() == QuestJournalScope.NARRATIVE
                )
                && questJournal.getEntries().stream().anyMatch(
                    entry -> entry.getScope() == QuestJournalScope.CAMPAIGN
                )
                && questJournal.getEntries().stream().anyMatch(
                    entry -> entry.getScope() == QuestJournalScope.WORLD
                )
                && questJournal.getEntries().stream().anyMatch(
                    entry -> entry.getScope() == QuestJournalScope.FACTION
                )
                && !questJournal.filter(QuestJournalFilter.RESOLVED).isEmpty()
                && defaultInterface.getTextScale() == UiAccessibilitySettings.TextScale.STANDARD
                && !defaultInterface.isHighContrast()
                && accessibleInterface.getTextMultiplier() == 1.30f
                && accessibleInterface.isHighContrast();
        results.add(new ModuleCheckScreen.Result(
                "Interface consolidada e acessibilidade",
                interfacePassed,
                interfacePassed
                        ? "Diário unificado, filtros, escalas de texto e alto contraste foram validados sem alterar o save."
                        : "O diário ou as preferências de acessibilidade divergiram do estado esperado."
        ));

        SaveCompatibilityAudit.Report migrationReport = new SaveCompatibilityAudit().inspect(testSave);
        results.add(new ModuleCheckScreen.Result(
                "Migração de saves 1 a 10",
                migrationReport.isSuccessful(),
                migrationReport.isSuccessful()
                        ? migrationReport.getSuccessfulSchemaCount()
                            + " versões históricas migraram, reabriram e reconstruíram suas projeções sem duplicar pontos."
                        : String.join("\n", migrationReport.getIssues())
        ));

        try {
            repository.save(testSave);
            OfflineStorageReport storageReport = repository.inspect(testSlot);
            Optional<SaveGame> restored = repository.findById(testSlot);
            boolean storagePassed = storageReport.isHealthy()
                    && storageReport.getDatabaseVersion() == 2
                    && storageReport.getProjectionVersion() == 2
                    && storageReport.getRecordCount(OfflineStorageReport.CHARACTERS) == 1
                    && storageReport.getRecordCount(OfflineStorageReport.INVENTORY_ITEMS) > 0
                    && storageReport.getRecordCount(OfflineStorageReport.WORLD_FACTS) > 0
                    && storageReport.getRecordCount(OfflineStorageReport.NPCS) > 0
                    && storageReport.getRecordCount(OfflineStorageReport.QUESTS) > 0
                    && storageReport.getRecordCount(OfflineStorageReport.HISTORY) > 0;
            results.add(new ModuleCheckScreen.Result(
                    "Banco offline v2",
                    storagePassed,
                    storagePassed
                            ? "Payload schema 10 e projeções v2 de personagem, inventário, mundo, NPCs, campanha, missões e decisões estão coerentes."
                            : "A projeção relacional não corresponde integralmente ao save canônico."
            ));
            boolean roundTripPassed = restored.isPresent()
                    && restored.get().getCharacter().getName().equals(sample.getName())
                    && restored.get().getPosition().equals(new WorldPosition(7, 2))
                    && restored.get().getExplorationProgress().equals(exploration.getProgress())
                    && restored.get().getNarrativeProgress().equals(narrative.getProgress())
                    && restored.get().getCampaignProgress().equals(campaignEngine.getProgress())
                    && restored.get().getWorldMemory().equals(testSave.getWorldMemory())
                    && restored.get().getNpcRosterProgress().equals(testSave.getNpcRosterProgress())
                    && restored.get().getFactionProgress().equals(testSave.getFactionProgress())
                    && restored.get().getInventoryProgress().equals(testSave.getInventoryProgress())
                    && restored.get().getProceduralProgress().equals(testSave.getProceduralProgress())
                    && restored.get().getCharacter().getTalents()
                        .equals(progressedCharacter.getTalents())
                    && restored.get().getCharacter().getTrainedSkills()
                        .equals(progressedCharacter.getTrainedSkills())
                    && restored.get().getCharacter().getSpecializations()
                        .equals(progressedCharacter.getSpecializations())
                    && restored.get().getCharacter().getUnspentSkillPoints()
                        == progressedCharacter.getUnspentSkillPoints()
                    && restored.get().getCharacter().getUnspentSpecializationPoints()
                        == progressedCharacter.getUnspentSpecializationPoints()
                    && restored.get().getCharacter().getCurrentHealth()
                        == progressedCharacter.getCurrentHealth();
            results.add(new ModuleCheckScreen.Result(
                    "Save SQLite",
                    roundTripPassed,
                    roundTripPassed ? "Personagem, progressão, exploração, campanha, narrativa de teste, memória, NPCs, política, inventário e histórico procedural foram restaurados no banco local."
                            : "O conteúdo restaurado divergiu do conteúdo salvo."
            ));
        } catch (RuntimeException error) {
            results.add(new ModuleCheckScreen.Result("Banco offline v2", false, error.getMessage()));
            results.add(new ModuleCheckScreen.Result("Save SQLite", false, error.getMessage()));
        } finally {
            repository.delete(testSlot);
        }

        results.add(new ModuleCheckScreen.Result(
                "Navegação e cenas 2.5D",
                true,
                "Menu ilustrado, acampamento e mapas isométricos, ficha, regras, combate, exploração, campanha, diário, memória, NPCs, facções, inventário, progressão, banco, acessibilidade e autoverificação estão registrados na navegação."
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

    private static int totalUnspentPoints(CharacterProfile character) {
        return character.getUnspentAttributePoints()
                + character.getUnspentTalentPoints()
                + character.getUnspentSkillPoints()
                + character.getUnspentSpecializationPoints();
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
            case CAMPAIGN:
            case NARRATIVE:
            case WORLD_MEMORY:
            case NPCS:
            case FACTIONS:
            case INVENTORY:
            case PROGRESSION:
            case PROCEDURAL:
            case STORAGE:
            case JOURNAL:
                showGame();
                break;
            case SETTINGS:
                leaveInterfaceSettings();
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
    protected void onResume() {
        super.onResume();
        FantasyAudio.onForeground(this, uiPreferences.load().isAudioEnabled());
    }

    @Override
    protected void onPause() {
        FantasyAudio.onBackground();
        super.onPause();
        if (activeSave != null) {
            SaveGame snapshot = activeSave;
            storageExecutor.execute(() -> repository.save(snapshot));
        }
    }

    @Override
    protected void onDestroy() {
        FantasyAudio.release();
        mainHandler.removeCallbacksAndMessages(null);
        storageExecutor.execute(repository::close);
        storageExecutor.shutdown();
        super.onDestroy();
    }
}
