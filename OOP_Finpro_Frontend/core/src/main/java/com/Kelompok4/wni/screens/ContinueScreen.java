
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

    // Asset tombol dan frame username.
    private final Texture returnButtonTexture;
    private final Texture usernameBoxTexture;
    private final Texture deleteButtonTexture;
    private final Texture playButtonTexture;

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

    private float buttonGap;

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

        // Memuat asset tombol dan frame username.
        returnButtonTexture = new Texture(
            Gdx.files.internal(
                "return_button.png"
            )
        );

        usernameBoxTexture = new Texture(
            Gdx.files.internal(
                "username_box.png"
            )
        );

        deleteButtonTexture = new Texture(
            Gdx.files.internal(
                "delete_button.png"
            )
        );

        playButtonTexture = new Texture(
            Gdx.files.internal(
                "play_button.png"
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

        // Filter asset tombol dan username.
        returnButtonTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        usernameBoxTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        deleteButtonTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        playButtonTexture.setFilter(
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

            // Posisi tombol Delete di sebelah kanan frame username.
            float deleteX =
                slotX[i] + slotWidth + buttonGap;

            float deleteY =
                slotY[i]
                    + (slotHeight - deleteHeight) / 2f;

            // Posisi tombol Play di sebelah kanan tombol Delete.
            float playX =
                deleteX + deleteWidth + buttonGap;

            float playY =
                slotY[i]
                    + (slotHeight - playHeight) / 2f;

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
     * Menggambar background.
     */
    private void drawBackground() {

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

        // Frame username dan tombol hanya ditampilkan
        // jika slot memiliki username terdaftar.
        for (int i = 0; i < MAX_PLAYERS; i++) {

            if (i < usernames.size) {

                // Frame username.
                batch.draw(
                    usernameBoxTexture,
                    slotX[i],
                    slotY[i],
                    slotWidth,
                    slotHeight
                );

                float deleteX =
                    slotX[i] + slotWidth + buttonGap;

                float deleteY =
                    slotY[i]
                        + (slotHeight - deleteHeight) / 2f;

                float playX =
                    deleteX + deleteWidth + buttonGap;

                float playY =
                    slotY[i]
                        + (slotHeight - playHeight) / 2f;

                // Tombol Delete.
                batch.draw(
                    deleteButtonTexture,
                    deleteX,
                    deleteY,
                    deleteWidth,
                    deleteHeight
                );

                // Tombol Play.
                batch.draw(
                    playButtonTexture,
                    playX,
                    playY,
                    playWidth,
                    playHeight
                );
            }
        }

        // Tombol kembali.
        batch.draw(
            returnButtonTexture,
            backX,
            backY,
            backWidth,
            backHeight
        );

        // Username.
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

        batch.end();
    }

    /**
     * Menggambar username pada satu slot.
     */
    private void drawPlayerSlot(
        int index,
        String username
    ) {

        // Ukuran font diperbesar 10%.
        float fontScale = 1.3f * 1.10f;

        font.getData().setScale(fontScale);

        font.setColor(
            Color.WHITE
        );

        layout.setText(
            font,
            username
        );

        // Batas ukuran teks agar tidak keluar dari frame.
        float textPadding = slotHeight * 0.40f;

        float maxTextWidth =
            slotWidth - textPadding * 2f;

        float maxTextHeight =
            slotHeight * 0.65f;

        // Menyesuaikan ukuran jika username terlalu panjang
        // atau tinggi teks terlalu besar.
        if (
            layout.width > maxTextWidth
                || layout.height > maxTextHeight
        ) {

            float widthScale =
                maxTextWidth / layout.width;

            float heightScale =
                maxTextHeight / layout.height;

            fontScale *= Math.min(
                widthScale,
                heightScale
            );

            font.getData().setScale(fontScale);

            layout.setText(
                font,
                username
            );
        }

        // Username digeser ke kanan sebesar 15%
        // dari tinggi frame dibandingkan posisi sebelumnya.
        float textX =
            slotX[index] + slotHeight * (0.25f + 0.15f);

        // Posisi vertikal tetap di tengah frame.
        float textY =
            slotY[index]
                + (slotHeight + layout.height) / 2f;

        // Penggambaran pertama.
        font.draw(
            batch,
            username,
            textX,
            textY
        );

        // Penggambaran kedua dengan offset kecil
        // untuk menghasilkan efek font lebih tebal.
        font.draw(
            batch,
            username,
            textX + 0.6f,
            textY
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

        titleWidth = width * 0.50f;

        titleHeight =
            titleWidth
                * titleTexture.getHeight()
                / titleTexture.getWidth();

        titleX =
            (width - titleWidth) / 2f;

        // Judul berada di bagian atas seperti pada gambar referensi.
        titleY =
            height - titleHeight - height * 0.035f;


        // ---------------------------------
        // CHARACTER
        // ---------------------------------

        characterWidth = width * 0.16f;

        characterHeight =
            characterWidth
                * characterTexture.getHeight()
                / characterTexture.getWidth();

        characterX =
            width * 0.045f;

        characterY =
            height * 0.015f;


        // ---------------------------------
        // PANEL
        // Hanya digunakan untuk posisi teks kosong.
        // Tidak digambar sebagai overlay.
        // ---------------------------------

        panelWidth = width * 0.68f;

        panelHeight = height * 0.60f;

        panelX = width * 0.16f;

        panelY = height * 0.12f;


        // ---------------------------------
        // BACK BUTTON
        // Ukuran diperbesar 15% dan rasio asset dipertahankan.
        // ---------------------------------

        backWidth = width * 0.075f * 1.15f;

        backHeight =
            backWidth
                * returnButtonTexture.getHeight()
                / returnButtonTexture.getWidth();

        backX =
            width - backWidth - width * 0.006f;

        backY =
            height - backHeight - height * 0.006f;


        // ---------------------------------
        // PLAYER SLOTS
        // ---------------------------------

        slotWidth = width * 0.565f;

        slotHeight = height * 0.085f;

        float firstSlotTop = height * 0.277f;

        float slotSpacing = height * 0.110f;

        for (int i = 0; i < MAX_PLAYERS; i++) {

            slotX[i] = width * 0.168f;

            slotY[i] =
                height
                    - firstSlotTop
                    - slotHeight
                    - i * slotSpacing;
        }


        // ---------------------------------
        // DELETE DAN PLAY BUTTON
        // ---------------------------------

        buttonGap = width * 0.010f;

        deleteHeight = slotHeight * 1.05f;

        deleteWidth =
            deleteHeight
                * deleteButtonTexture.getWidth()
                / deleteButtonTexture.getHeight();

        playHeight = slotHeight * 1.05f;

        playWidth =
            playHeight
                * playButtonTexture.getWidth()
                / playButtonTexture.getHeight();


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

        returnButtonTexture.dispose();

        usernameBoxTexture.dispose();

        deleteButtonTexture.dispose();

        playButtonTexture.dispose();

        shapeRenderer.dispose();

        disposed = true;
    }
}
