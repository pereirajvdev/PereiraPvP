package com.pereirapvp.pvp.keystrokes;

import com.pereirapvp.pvp.keystrokes.components.*;
import com.pereirapvp.pvp.keystrokes.config.*;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.DeltaTracker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;

public class KeystrokeOverlay implements HudRenderCallback
{    
    public static final double REACH_RADIUS = 6.0; // Raio de alcance em blocos
	public static final double MIN_DISTANCE = 3.0; // Distância mínima para bloqueio
	public static double distanceToClosestPlayer = 0.0; // Distância default
	public static double reachDistance = 0; // Última distância calculada (em metros)
    public static String coord = "x y z"; // Coordenadas do jogador
    public static String cardinal = "N"; // Coordenadas cardinais do jogador
    public static String fps = "0 fps"; // Frames por segundo

    @Override
    public void onHudRender(GuiGraphics context, DeltaTracker tickCounter)
    {
        KeystrokesConfig config = KeystrokesConfig.loadConfig();

        Minecraft client = Minecraft.getInstance();
        if (client == null || client.options.hideGui || client.getDebugOverlay().showDebugScreen())
        {
            return;
        }

        // Renderizar os outros botões
        int x = (int) (KeystrokesConfigConstants.HORIZONTAL_SLIDER / client.getWindow().getGuiScale());
        int updatedRowWidth = (int) (KeystrokesConfigConstants.ROW_WIDTH);
        int updatedRowHeightNormal = (int) (KeystrokesConfigConstants.ROW_HEIGHT_NORMAL);
        int updatedRowHeightSmall = (int) (KeystrokesConfigConstants.ROW_HEIGHT_SMALL);

        ArrayList<Row> unfinishedRows = new ArrayList<>();
        if (config.showMovement)
        {
            unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightNormal, new KeyMapping[]{null, client.options.keyUp, null}));
            unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightNormal, new KeyMapping[]{client.options.keyLeft, client.options.keyDown, client.options.keyRight}));
        }
        if (config.showJump)
        {
            unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightSmall, new KeyMapping[]{client.options.keyJump}));
        }
        if (config.showClick)
        {
            unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightNormal, new KeyMapping[]{client.options.keyAttack, client.options.keyUse}));
        }

        ArrayList<Row> rows = new ArrayList<>();
        for (int i = 0; i < unfinishedRows.size(); i++)
        {
            Row row = unfinishedRows.get(i);
            int height = (int) (KeystrokesConfigConstants.VERTICAL_SLIDER / client.getWindow().getGuiScale()) + PositionGui.ROW_SEPARATOR_SIZE * i;
            for (int j = 0; j < i; j++)
            {
                height += rows.get(j).getHeight();
            }
            row.setY(height);
            rows.add(row);
        }

        for (Row row : rows)
        {
            row.render(context);
        }

        // ===========================
        // RENDER INDEPENDENT ROWS
        // ===========================
        if (config.showIndependentAtk)
        {
            // Criar botão específico
            RenderableButton atkButton = new RenderableButton(
                    config.atkButtonX, 
                    config.atkButtonY, 
                    (int) (KeystrokesConfigConstants.ATKBUTTON_ROW_WIDTH), 
                    (int) (KeystrokesConfigConstants.ATKBUTTON_ROW_HEIGHT_NORMAL), 
                    config.showIndependentAtkButtonBackground, 
                    client.options.keyAttack, 
                    config.showIndependentAtkButtonBackground,
                    config
            );

            atkButton.render(context);
        }

        if (config.showDistance) { renderDistanceButton(context, config);}
        if (config.showReach) {    renderReachButton(context, config);}
        if (config.showCoord) {    renderCoordButton(context, config);}
        if (config.showCardinal) { renderCardinalButton(context, config);}
        if (config.showFps) {      renderFpsButton(context, config);}

        updateDistanceToClosestPlayer();
    }

    /**
     * Calcula a distância para o jogador mais próximo e retorna o texto formatado.
     */
    private double getPlayerDistance() {
        Minecraft client = Minecraft.getInstance();

        if (client.player != null && client.level != null) {
            // Define a área de alcance (um "cubo" ao redor do jogador)
            AABB reachBox = client.player.getBoundingBox().inflate(REACH_RADIUS);

            // Encontra o jogador mais próximo dentro do alcance
            Player closestPlayer = client.level.getEntitiesOfClass(Player.class, reachBox, entity -> entity != client.player)
                    .stream()
                    .min((player1, player2) -> {
                        double dist1 = client.player.distanceTo(player1);
                        double dist2 = client.player.distanceTo(player2);
                        return Double.compare(dist1, dist2);
                    })
                    .orElse(null); // Caso nenhum jogador seja encontrado

            // Atualiza a distância
            if (closestPlayer != null) {

                return client.player.distanceTo(closestPlayer);
            } else {
                return 0;
            }
        }
        return 0;
    }

    /**
     * Renderiza um Row independente exibindo a distância até o jogador mais próximo, se houver.
     */
    private void renderDistanceButton(GuiGraphics context, KeystrokesConfig config) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.player == null || client.level == null) return;

        // Cálculo do texto de distância
        double distance = getPlayerDistance(); // Obtém o texto formatado

        // Posição do Row de distância
        int x = config.distanceButtonX;
        int y = config.distanceButtonY;
        int rowWidth = (int) (KeystrokesConfigConstants.DISTANCEBUTTON_ROW_WIDTH);
        int rowHeight = (int) (KeystrokesConfigConstants.DISTANCEBUTTON_ROW_HEIGHT_NORMAL);

        RenderableButtonNumber distanceButton = new RenderableButtonNumber(
                x, y, rowWidth, rowHeight,
                config.showDistanceButtonBackground, distance,
                "distance",
                config
                );
        distanceButton.render(context);
    }

    /**
     * Renderiza o row com "Reach" com o alcance que foi registrado.
     */
    private void renderReachButton(GuiGraphics context, KeystrokesConfig config) {
        int x = config.reachButtonX;
        int y = config.reachButtonY;
        int buttonWidth = (int) (KeystrokesConfigConstants.REACHBUTTON_ROW_WIDTH);
        int buttonHeight = (int) (KeystrokesConfigConstants.REACHBUTTON_ROW_HEIGHT_NORMAL);

        // Botão para alcance
        RenderableButtonNumber reachButton = new RenderableButtonNumber(
                x, y, buttonWidth, buttonHeight,
                config.showReachButtonBackground, reachDistance,
                "reach",
                config
        );
        reachButton.render(context); // Renderiza o botão na tela
    }

    /**
     * Renderiza o botão com as coordenadas do jogador.
     */
    private void renderCoordButton(GuiGraphics context, KeystrokesConfig config) {
        int xCoord = config.coordButtonX;
        int yCoord = config.coordButtonY;
        int rowWidth = (int) (KeystrokesConfigConstants.COORDBUTTON_ROW_WIDTH);
        int rowHeight = (int) (KeystrokesConfigConstants.COORDBUTTON_ROW_HEIGHT_NORMAL);

        updateCoord();

        RenderableButtonString coordButton = new RenderableButtonString(
                xCoord, yCoord, rowWidth, rowHeight,
                config.showCoordButtonBackground, KeystrokeOverlay.coord,
                config
        );
        coordButton.render(context);
    }

    /**
     * Renderiza o botão com as coordenadas do jogador.
     */
    private void renderCardinalButton(GuiGraphics context, KeystrokesConfig config) {
        int xCardinal = config.cardinalButtonX;
        int yCardinal = config.cardinalButtonY;
        int rowWidth = (int) (KeystrokesConfigConstants.CARDINALBUTTON_ROW_WIDTH);
        int rowHeight = (int) (KeystrokesConfigConstants.CARDINALBUTTON_ROW_HEIGHT_NORMAL);

        updateCardinal();

        RenderableButtonString cardinalButton = new RenderableButtonString(
                xCardinal, yCardinal, rowWidth, rowHeight,
                config.showCardinalButtonBackground, KeystrokeOverlay.cardinal,
                config
        );
        cardinalButton.render(context);
    }

    /**
     * Renderiza o botão com as fps
     */
    private void renderFpsButton(GuiGraphics context, KeystrokesConfig config) {
        int xFps = config.fpsButtonX;
        int yFps = config.fpsButtonY;
        int rowWidth = (int) (KeystrokesConfigConstants.FPSBUTTON_ROW_WIDTH);
        int rowHeight = (int) (KeystrokesConfigConstants.FPSBUTTON_ROW_HEIGHT_NORMAL);

        updateFps();

        RenderableButtonString fpsButton = new RenderableButtonString(
                xFps, yFps, rowWidth, rowHeight,
                config.showFpsButtonBackground, KeystrokeOverlay.fps,
                config
        );
        fpsButton.render(context);
    }

    /**
	 * Atualiza a distância para o jogador mais próximo.
	 */
	public static void updateDistanceToClosestPlayer() {
		Minecraft client = Minecraft.getInstance();

		if (client.player != null && client.level != null) {
			// Define a área de alcance (um "cubo" ao redor do jogador)
			AABB reachBox = client.player.getBoundingBox().inflate(REACH_RADIUS);

			// Encontra o jogador mais próximo dentro do alcance
			Player closestPlayer = client.level.getEntitiesOfClass(Player.class, reachBox, entity -> entity != client.player)
					.stream()
					.min((player1, player2) -> {
						double dist1 = client.player.distanceTo(player1);
						double dist2 = client.player.distanceTo(player2);
						return Double.compare(dist1, dist2);
					})
					.orElse(null); // Caso nenhum jogador seja encontrado

			// Atualiza a distância, ou define como 0.0 se não houver jogadores próximos
			if (closestPlayer != null) {
				distanceToClosestPlayer = client.player.distanceTo(closestPlayer);
			} else {
				distanceToClosestPlayer = 0.0;
			}
		}
	}

    /**
     * Atualiza as fps
     */
    public static void updateFps() {
        Minecraft client = Minecraft.getInstance();
        KeystrokeOverlay.fps = String.format("%d fps", client.getFps());
    }
    /**
	 * Lida com o evento de ataque, calcula a distância e atualiza a variável global `reachDistance`.
	 */
	public static void handleAttackEvent(Player player, Entity target) {
		if (player instanceof Player) {
			Minecraft client = Minecraft.getInstance();

			// Certifica que estamos lidando com jogador visível no mundo e com jogador válido
			if (client.player != null && target instanceof Player && !client.player.equals(target)) {
				KeystrokeOverlay.reachDistance = client.player.distanceTo(target);
			}
		}
	}

    /**
     * Atualiza as coordenadas do jogador.
     */
    public static void updateCoord() {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player != null) {
            double x = player.getX();
            double y = player.getY();
            double z = player.getZ();
            String coord = String.format("x %d, y %d, z %d", (int) x, (int) y, (int) z);
            KeystrokeOverlay.coord = coord;
        }
    }

    /**
     * Atualiza as coordenadas cardinais do jogador.
     */
    public static void updateCardinal() {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player != null) {
            float yaw = player.getYRot();

            // Normaliza o yaw para 0–360
            yaw = (yaw % 360 + 360) % 360;

            String cardinal;

            if (yaw >= 45 && yaw < 135) {           cardinal = "W";
            } else if (yaw >= 135 && yaw < 225) {   cardinal = "N";
            } else if (yaw >= 225 && yaw < 315) {   cardinal = "E";
            } else {                                cardinal = "S";}

            KeystrokeOverlay.cardinal = cardinal;
        }
    }
}