
package com.Kelompok4.wni.screens;

import com.Kelompok4.wni.WNISimulatorGame;
import com.Kelompok4.wni.managers.PlayerDataManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;

/**
 * ContinueScreen
 *
 * Menampilkan daftar pemain yang sudah terdaftar
 * dan memungkinkan pemain melanjutkan permainan.
 *
 * Fitur:
 * - Menampilkan background dan karakter.
 * - Menampilkan daftar username pemain.
 * - Memilih pemain untuk melanjutkan permainan.
 * - Menghapus pemain dengan dialog konfirmasi.
 * - Kembali ke MainMenuScreen.
 */
public class ContinueScreen extends ScreenAdapter {

    private static final int MAX_PLAYERS =
        PlayerDataManager.MAX_PLAYERS;

    private final WNISimulatorGame game;
    private final PlayerDataManager playerDataManager;

    private final OrthographicCamera camera;
    private final ShapeRenderer shapeRenderer;
    private final GlyphLayout layout;
    private final BitmapFont font;

    private final SpriteBatch batch;

    // Asset tampilan.
    private final Texture backgroundTexture;
    private final Texture characterTexture;
    private final Texture titleTexture;

    // Daftar username pemain.
    private Array<String> usernames;

    // Posisi dan ukuran panel.
    private float panelX;
    private float panelY;
    private float panelWidth;
    private float panelHeight;

    // Posisi dan ukuran tombol Back.
    private float backX;
    private float backY;
    private float backWidth;
    private float backHeight;

    // Posisi slot pemain.
    private final float[] slotX;
    private final float[] slotY;

    private float slotWidth;
    private float slotHeight;

    // Ukuran tombol Play.
    private float playWidth;
    private float playHeight;

    // Ukuran tombol Delete.
    private float deleteWidth;
    private float deleteHeight;

    // Posisi dan ukuran judul.
    private float titleX;
    private float titleY;
    private float titleWidth;
    private float titleHeight;

    // Posisi dan ukuran karakter.
    private float characterX;
    private float characterY;
    private float characterWidth;
    private float characterHeight;

    // Dialog konfirmasi penghapusan.
    private boolean showDeleteConfirmation = false;

    private String pendingDeleteUsername;
    private String deleteMessage = "";

    private float dialogX;
    private float dialogY;
    private float dialogWidth;
    private float dialogHeight;

    private float confirmX;
    private float confirmY;

    private float cancelX;
    private float cancelY;

    private float dialogButtonWidth;
    private float dialogButtonHeight;

    private boolean disposed = false;

    /**
     * Constructor ContinueScreen.
     */
    public ContinueScreen(WNISimulatorGame game) {

        this.game = game;

        playerDataManager = new PlayerDataManager();

        camera = new OrthographicCamera();

        camera.setToOrtho(
            false,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        shapeRenderer = new ShapeRenderer();

        layout = new GlyphLayout();

        font = game.getFont();

        batch = game.getBatch();

        usernames = new Array<>();

        slotX = new float[MAX_PLAYERS];
        slotY = new float[MAX_PLAYERS];

        // Memuat background.
        backgroundTexture = new Texture(
            Gdx.files.internal(
                "wni-simulator_background.png"
            )
        );

        // Memuat karakter standar.
        characterTexture = new Texture(
            Gdx.files.internal(
                "karakter_standar.png"
            )
        );

        // Memuat judul WNI Simulator.
        titleTexture = new Texture(
            Gdx.files.internal(
                "wni-simulator_title.png"
            )
        );

        // Filter background dan judul.
        backgroundTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        titleTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        // Menjaga pixel art karakter tetap tajam.
        characterTexture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        calculateLayout(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
    }

    /**
     * Dipanggil ketika ContinueScreen ditampilkan.
     */
    @Override
    public void show() {

        refreshUsernames();

        Gdx.input.setInputProcessor(
            new InputAdapter() {

                @Override
                public boolean touchDown(
                    int screenX,
                    int screenY,
                    int pointer,
                    int button
                ) {

                    if (button != Input.Buttons.LEFT) {
                        return false;
                    }

                    // Mengubah koordinat layar
                    // menjadi koordinat game.
                    float x = screenX;

                    float y =
                        Gdx.graphics.getHeight()
                            - screenY;

                    handleTouch(x, y);

                    return true;
                }

                @Override
                public boolean keyDown(int keycode) {

                    if (keycode == Input.Keys.ESCAPE) {

                        returnToMainMenu();

                        return true;
                    }

                    return false;
                }
            }
        );
    }

    /**
     * Mengambil daftar username yang tersimpan.
     */
    private void refreshUsernames() {

        usernames =
            playerDataManager.getRegisteredUsernames();
    }

    /**
     * Memproses klik tombol.
     */
    private void handleTouch(
        float x,
        float y
    ) {

        // ---------------------------------
        // Dialog konfirmasi Delete
        // ---------------------------------

        if (showDeleteConfirmation) {

            // Tombol konfirmasi.
            if (contains(
                x,
                y,
                confirmX,
                confirmY,
                dialogButtonWidth,
                dialogButtonHeight
            )) {

                confirmDeletePlayer();

                return;
            }

            // Tombol batal.
            if (contains(
                x,
                y,
                cancelX,
                cancelY,
                dialogButtonWidth,
                dialogButtonHeight
            )) {

                showDeleteConfirmation = false;

                pendingDeleteUsername = null;

                deleteMessage = "";

                return;
            }

            // Mengabaikan klik lain
            // selama dialog terbuka.
            return;
        }

        // ---------------------------------
        // Tombol Back
        // ---------------------------------

        if (contains(
            x,
            y,
            backX,
            backY,
            backWidth,
            backHeight
        )) {

            returnToMainMenu();

            return;
        }

        // ---------------------------------
        // Tombol Play dan Delete
        // ---------------------------------

        for (int i = 0; i < usernames.size; i++) {

            // Posisi tombol Delete.
            float deleteX =
                slotX[i]
                    + slotWidth
                    - deleteWidth
                    - 15f;

            float deleteY =
                slotY[i]
                    + (slotHeight - deleteHeight)
                    / 2f;

            // Posisi tombol Play.
            float playX =
                deleteX
                    - playWidth
                    - 10f;

            float playY =
                slotY[i]
                    + (slotHeight - playHeight)
                    / 2f;

            // Klik Delete.
            if (contains(
                x,
                y,
                deleteX,
                deleteY,
                deleteWidth,
                deleteHeight
            )) {

                requestDelete(
                    usernames.get(i)
                );

                return;
            }

            // Klik Play.
            if (contains(
                x,
                y,
                playX,
                playY,
                playWidth,
                playHeight
            )) {

                selectPlayer(
                    usernames.get(i)
                );

                return;
            }
        }
    }

    /**
     * Memilih pemain berdasarkan username.
     */
    private void selectPlayer(String username) {

        if (
            username == null
                || username.trim().isEmpty()
        ) {

            return;
        }

        Gdx.input.setInputProcessor(null);

        // Melanjutkan permainan berdasarkan username.
        game.setScreen(
            new GameScreen(
                game,
                username
            )
        );
    }

    /**
     * Menampilkan dialog konfirmasi Delete.
     */
    private void requestDelete(String username) {

        pendingDeleteUsername = username;

        showDeleteConfirmation = true;

        deleteMessage = "";

        calculateConfirmationLayout();
    }

    /**
     * Mengatur posisi dialog konfirmasi.
     */
    private void calculateConfirmationLayout() {

        dialogWidth = Math.min(
            420f,
            Gdx.graphics.getWidth() - 40f
        );

        dialogHeight = 190f;

        dialogX =
            (Gdx.graphics.getWidth() - dialogWidth)
                / 2f;

        dialogY =
            (Gdx.graphics.getHeight() - dialogHeight)
                / 2f;

        float gap = 20f;

        confirmX =
            dialogX
                + (
                dialogWidth
                    - (
                    2f * dialogButtonWidth
                        + gap
                )
            ) / 2f;

        cancelX =
            confirmX
                + dialogButtonWidth
                + gap;

        confirmY = dialogY + 25f;

        cancelY = confirmY;
    }

    /**
     * Menghapus pemain setelah konfirmasi.
     */
    private void confirmDeletePlayer() {

        if (pendingDeleteUsername == null) {
            return;
        }

        boolean deleted =
            playerDataManager.deletePlayer(
                pendingDeleteUsername
            );

        if (deleted) {

            refreshUsernames();

            showDeleteConfirmation = false;

            pendingDeleteUsername = null;

            deleteMessage = "";

        } else {

            deleteMessage =
                "Gagal menghapus pemain.";
        }
    }

    /**
     * Kembali ke MainMenuScreen.
     */
    private void returnToMainMenu() {

        Gdx.input.setInputProcessor(null);

        game.setScreen(
            new MainMenuScreen(game)
        );
    }

    /**
     * Memeriksa apakah titik berada
     * di dalam area tombol.
     */
    private boolean contains(
        float x,
        float y,
        float rectX,
        float rectY,
        float rectWidth,
        float rectHeight
    ) {

        return x >= rectX
            && x <= rectX + rectWidth
            && y >= rectY
            && y <= rectY + rectHeight;
    }

    /**
     * Menggambar ContinueScreen.
     */
    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(
            0f,
            0f,
            0f,
            1f
        );

        Gdx.gl.glClear(
            GL20.GL_COLOR_BUFFER_BIT
        );

        camera.update();

        batch.setProjectionMatrix(
            camera.combined
        );

        shapeRenderer.setProjectionMatrix(
            camera.combined
        );

        // Background dan panel.
        drawBackground();

        // Judul, karakter, dan daftar pemain.
        drawInterface();

        // Dialog konfirmasi.
        if (showDeleteConfirmation) {

            drawConfirmationDialog();
        }
    }

    /**
     * Menggambar background dan panel.
     */
    private void drawBackground() {

        // Menggambar background menggunakan SpriteBatch.
        batch.begin();

        batch.setColor(
            Color.WHITE
        );

        batch.draw(
            backgroundTexture,
            0f,
            0f,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        batch.end();

        // Overlay gelap.
        Gdx.gl.glEnable(GL20.GL_BLEND);

        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        shapeRenderer.begin(
            ShapeRenderer.ShapeType.Filled
        );

        shapeRenderer.setColor(
            0f,
            0f,
            0f,
            0.65f
        );

        shapeRenderer.rect(
            0f,
            0f,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        // Panel daftar pemain.
        shapeRenderer.setColor(
            0.08f,
            0.10f,
            0.16f,
            0.75f
        );

        shapeRenderer.rect(
            panelX,
            panelY,
            panelWidth,
            panelHeight
        );

        // Slot username.
        for (int i = 0; i < MAX_PLAYERS; i++) {

            shapeRenderer.setColor(
                0.20f,
                0.23f,
                0.32f,
                0.90f
            );

            shapeRenderer.rect(
                slotX[i],
                slotY[i],
                slotWidth,
                slotHeight
            );

            // Tombol hanya ditampilkan
            // untuk slot yang memiliki pemain.
            if (i < usernames.size) {

                float deleteX =
                    slotX[i]
                        + slotWidth
                        - deleteWidth
                        - 15f;

                float deleteY =
                    slotY[i]
                        + (slotHeight - deleteHeight)
                        / 2f;

                float playX =
                    deleteX
                        - playWidth
                        - 10f;

                float playY =
                    slotY[i]
                        + (slotHeight - playHeight)
                        / 2f;

                // Tombol Play.
                shapeRenderer.setColor(
                    0.10f,
                    0.60f,
                    0.35f,
                    1f
                );

                shapeRenderer.rect(
                    playX,
                    playY,
                    playWidth,
                    playHeight
                );

                // Tombol Delete.
                shapeRenderer.setColor(
                    0.75f,
                    0.18f,
                    0.22f,
                    1f
                );

                shapeRenderer.rect(
                    deleteX,
                    deleteY,
                    deleteWidth,
                    deleteHeight
                );
            }
        }

        // Tombol Back.
        shapeRenderer.setColor(
            0.30f,
            0.45f,
            0.60f,
            1f
        );

        shapeRenderer.rect(
            backX,
            backY,
            backWidth,
            backHeight
        );

        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    /**
     * Menggambar judul, karakter,
     * daftar pemain, dan tombol.
     */
    private void drawInterface() {

        batch.begin();

        batch.setColor(
            Color.WHITE
        );

        // Judul WNI Simulator.
        batch.draw(
            titleTexture,
            titleX,
            titleY,
            titleWidth,
            titleHeight
        );

        // Karakter standar.
        batch.draw(
            characterTexture,
            characterX,
            characterY,
            characterWidth,
            characterHeight
        );

        // Daftar username.
        if (usernames.isEmpty()) {

            drawCentered(
                "BELUM ADA PEMAIN",
                panelY + panelHeight / 2f,
                1.4f,
                Color.WHITE
            );

            drawCentered(
                "Silakan buat pemain baru terlebih dahulu.",
                panelY + panelHeight / 2f - 35f,
                0.9f,
                Color.LIGHT_GRAY
            );

        } else {

            for (int i = 0; i < usernames.size; i++) {

                drawPlayerSlot(
                    i,
                    usernames.get(i)
                );
            }
        }

        // Teks Back.
        drawCenteredAt(
            "BACK",
            backX + backWidth / 2f,
            backY + backHeight / 2f + 7f,
            1.2f,
            Color.WHITE
        );

        batch.end();
    }

    /**
     * Menggambar username dan tombol
     * Play serta Delete pada satu slot.
     */
    private void drawPlayerSlot(
        int index,
        String username
    ) {

        // Username.
        font.getData().setScale(1.3f);

        font.setColor(
            Color.WHITE
        );

        layout.setText(
            font,
            username
        );

        float textX =
            slotX[index] + 20f;

        float textY =
            slotY[index]
                + (slotHeight + layout.height)
                / 2f;

        font.draw(
            batch,
            username,
            textX,
            textY
        );

        // Posisi tombol Delete.
        float deleteX =
            slotX[index]
                + slotWidth
                - deleteWidth
                - 15f;

        float deleteY =
            slotY[index]
                + (slotHeight - deleteHeight)
                / 2f;

        // Posisi tombol Play.
        float playX =
            deleteX
                - playWidth
                - 10f;

        float playY =
            slotY[index]
                + (slotHeight - playHeight)
                / 2f;

        // Teks PLAY.
        font.getData().setScale(1.1f);

        layout.setText(
            font,
            "PLAY"
        );

        float playTextX =
            playX
                + (playWidth - layout.width)
                / 2f;

        float playTextY =
            playY
                + (playHeight + layout.height)
                / 2f;

        font.draw(
            batch,
            "PLAY",
            playTextX,
            playTextY
        );

        // Teks DELETE.
        font.getData().setScale(0.9f);

        layout.setText(
            font,
            "DELETE"
        );

        float deleteTextX =
            deleteX
                + (deleteWidth - layout.width)
                / 2f;

        float deleteTextY =
            deleteY
                + (deleteHeight + layout.height)
                / 2f;

        font.draw(
            batch,
            "DELETE",
            deleteTextX,
            deleteTextY
        );

        // Mengembalikan ukuran font.
        font.getData().setScale(1f);

        font.setColor(
            Color.WHITE
        );
    }

    /**
     * Menggambar dialog konfirmasi Delete.
     */
    private void drawConfirmationDialog() {

        Gdx.gl.glEnable(GL20.GL_BLEND);

        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        shapeRenderer.begin(
            ShapeRenderer.ShapeType.Filled
        );

        // Overlay dialog.
        shapeRenderer.setColor(
            0f,
            0f,
            0f,
            0.70f
        );

        shapeRenderer.rect(
            0f,
            0f,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        // Panel dialog.
        shapeRenderer.setColor(
            0.13f,
            0.16f,
            0.25f,
            1f
        );

        shapeRenderer.rect(
            dialogX,
            dialogY,
            dialogWidth,
            dialogHeight
        );

        // Tombol konfirmasi.
        shapeRenderer.setColor(
            0.75f,
            0.18f,
            0.22f,
            1f
        );

        shapeRenderer.rect(
            confirmX,
            confirmY,
            dialogButtonWidth,
            dialogButtonHeight
        );

        // Tombol batal.
        shapeRenderer.setColor(
            0.30f,
            0.34f,
            0.43f,
            1f
        );

        shapeRenderer.rect(
            cancelX,
            cancelY,
            dialogButtonWidth,
            dialogButtonHeight
        );

        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();

        drawCentered(
            "HAPUS PEMAIN?",
            dialogY + dialogHeight - 40f,
            1.4f,
            Color.WHITE
        );

        drawCentered(
            "Hapus data " + pendingDeleteUsername + "?",
            dialogY + dialogHeight - 80f,
            0.9f,
            Color.LIGHT_GRAY
        );

        if (!deleteMessage.isEmpty()) {

            drawCentered(
                deleteMessage,
                dialogY + dialogHeight - 110f,
                0.8f,
                Color.RED
            );
        }

        drawButtonText(
            "YES",
            confirmX,
            confirmY
        );

        drawButtonText(
            "CANCEL",
            cancelX,
            cancelY
        );

        batch.end();
    }

    /**
     * Menggambar teks di tengah tombol dialog.
     */
    private void drawButtonText(
        String text,
        float x,
        float y
    ) {

        font.getData().setScale(0.9f);

        font.setColor(
            Color.WHITE
        );

        layout.setText(
            font,
            text
        );

        float textX =
            x
                + (dialogButtonWidth - layout.width)
                / 2f;

        float textY =
            y
                + (dialogButtonHeight + layout.height)
                / 2f;

        font.draw(
            batch,
            text,
            textX,
            textY
        );

        font.getData().setScale(1f);

        font.setColor(
            Color.WHITE
        );
    }

    /**
     * Menggambar teks di tengah layar.
     */
    private void drawCentered(
        String text,
        float y,
        float scale,
        Color color
    ) {

        if (text == null || text.isEmpty()) {
            return;
        }

        font.getData().setScale(
            scale
        );

        font.setColor(
            color
        );

        layout.setText(
            font,
            text
        );

        float x =
            (Gdx.graphics.getWidth() - layout.width)
                / 2f;

        font.draw(
            batch,
            text,
            x,
            y
        );

        font.getData().setScale(1f);

        font.setColor(
            Color.WHITE
        );
    }

    /**
     * Menggambar teks pada titik tengah
     * horizontal tertentu.
     */
    private void drawCenteredAt(
        String text,
        float centerX,
        float y,
        float scale,
        Color color
    ) {

        font.getData().setScale(
            scale
        );

        font.setColor(
            color
        );

        layout.setText(
            font,
            text
        );

        float x =
            centerX - layout.width / 2f;

        font.draw(
            batch,
            text,
            x,
            y
        );

        font.getData().setScale(1f);

        font.setColor(
            Color.WHITE
        );
    }

    /**
     * Mengatur posisi dan ukuran komponen
     * berdasarkan ukuran layar.
     */
    private void calculateLayout(
        int width,
        int height
    ) {

        // ---------------------------------
        // TITLE
        // ---------------------------------

        titleWidth = width * 0.58f;

        titleHeight =
            titleWidth
                * titleTexture.getHeight()
                / titleTexture.getWidth();

        titleX =
            (width - titleWidth) / 2f;

        titleY =
            height * 0.82f;


        // ---------------------------------
        // CHARACTER
        // ---------------------------------

        characterWidth = width * 0.15f;

        characterHeight =
            characterWidth
                * characterTexture.getHeight()
                / characterTexture.getWidth();

        characterX =
            width * 0.025f;

        characterY =
            height * 0.045f;


        // ---------------------------------
        // PANEL
        // ---------------------------------

        panelWidth =
            Math.min(
                width * 0.62f,
                width - 40f
            );

        panelHeight =
            Math.min(
                height * 0.62f,
                height - 40f
            );

        panelX =
            width * 0.30f;

        panelY =
            height * 0.12f;


        // ---------------------------------
        // BACK BUTTON
        // ---------------------------------

        backWidth = width * 0.075f;

        backHeight = 44f;

        backX =
            width - backWidth - 20f;

        backY =
            height - backHeight - 10f;


        // ---------------------------------
        // PLAYER SLOT
        // ---------------------------------

        slotWidth =
            panelWidth - 40f;

        slotHeight =
            Math.min(
                65f,
                (panelHeight - 100f) / MAX_PLAYERS
            );

        float firstSlotY =
            panelY + panelHeight - 100f;

        float slotSpacing =
            slotHeight + 10f;

        for (int i = 0; i < MAX_PLAYERS; i++) {

            slotX[i] =
                panelX + 20f;

            slotY[i] =
                firstSlotY - i * slotSpacing;
        }


        // ---------------------------------
        // PLAY BUTTON
        // ---------------------------------

        playWidth = 100f;

        playHeight = 46f;


        // ---------------------------------
        // DELETE BUTTON
        // ---------------------------------

        deleteWidth = 100f;

        deleteHeight = 46f;


        // ---------------------------------
        // CONFIRMATION DIALOG
        // ---------------------------------

        dialogButtonWidth = 130f;

        dialogButtonHeight = 44f;

        if (showDeleteConfirmation) {

            calculateConfirmationLayout();
        }
    }

    /**
     * Menyesuaikan tampilan ketika ukuran
     * window berubah.
     */
    @Override
    public void resize(
        int width,
        int height
    ) {

        if (width <= 0 || height <= 0) {
            return;
        }

        camera.setToOrtho(
            false,
            width,
            height
        );

        camera.update();

        calculateLayout(
            width,
            height
        );

        if (showDeleteConfirmation) {

            calculateConfirmationLayout();
        }
    }

    /**
     * Melepaskan InputProcessor.
     */
    @Override
    public void hide() {

        Gdx.input.setInputProcessor(null);
    }

    /**
     * Membersihkan resource.
     */
    @Override
    public void dispose() {

        if (disposed) {
            return;
        }

        backgroundTexture.dispose();

        characterTexture.dispose();

        titleTexture.dispose();

        shapeRenderer.dispose();

        disposed = true;
    }
}
