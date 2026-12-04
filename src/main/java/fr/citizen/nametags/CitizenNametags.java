package fr.citizen.nametags;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(CitizenNametags.MOD_ID)
public final class CitizenNametags {
    public static final String MOD_ID = "citizennametags";
    private static final String TEAM_NAME = "citizen_nametags_hidden";

    public CitizenNametags() {
    }

    @EventBusSubscriber(modid = MOD_ID, bus = EventBusSubscriber.Bus.GAME)
    public static final class Events {
        private Events() {
        }

        @SubscribeEvent
        public static void onServerStarted(ServerStartedEvent event) {
            applyToServer(event.getServer());
        }

        @SubscribeEvent
        public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                applyToPlayer(player);
                hideTeams(player.getServer().getScoreboard());
            }
        }

        @SubscribeEvent
        public static void onServerTick(ServerTickEvent.Post event) {
            if (event.getServer().getTickCount() % 40 == 0) {
                hideTeams(event.getServer().getScoreboard());
                ensureOnlinePlayersAreCovered(event.getServer());
            }
        }

        private static void applyToServer(MinecraftServer server) {
            Scoreboard scoreboard = server.getScoreboard();
            hideTeams(scoreboard);
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                applyToPlayer(player);
            }
        }

        private static void hideTeams(Scoreboard scoreboard) {
            for (PlayerTeam team : scoreboard.getPlayerTeams()) {
                hide(team);
            }
        }

        private static void ensureOnlinePlayersAreCovered(MinecraftServer server) {
            Scoreboard scoreboard = server.getScoreboard();
            PlayerTeam hiddenTeam = scoreboard.getPlayerTeam(TEAM_NAME);
            if (hiddenTeam == null) {
                hiddenTeam = scoreboard.addPlayerTeam(TEAM_NAME);
            }
            hide(hiddenTeam);

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (scoreboard.getPlayersTeam(player.getScoreboardName()) == null) {
                    scoreboard.addPlayerToTeam(player.getScoreboardName(), hiddenTeam);
                }
            }
        }

        // N'envoie la mise à jour aux joueurs que si la règle a changé (évite l'envoi toutes les 2 s)
        private static void hide(PlayerTeam team) {
            if (team.getNameTagVisibility() != Team.Visibility.NEVER) {
                team.setNameTagVisibility(Team.Visibility.NEVER);
            }
        }

        private static void applyToPlayer(ServerPlayer player) {
            Scoreboard scoreboard = player.getServer().getScoreboard();
            PlayerTeam currentTeam = scoreboard.getPlayersTeam(player.getScoreboardName());
            if (currentTeam != null) {
                hide(currentTeam);
                return;
            }

            PlayerTeam hiddenTeam = scoreboard.getPlayerTeam(TEAM_NAME);
            if (hiddenTeam == null) {
                hiddenTeam = scoreboard.addPlayerTeam(TEAM_NAME);
            }
            hide(hiddenTeam);
            scoreboard.addPlayerToTeam(player.getScoreboardName(), hiddenTeam);
        }
    }
}
