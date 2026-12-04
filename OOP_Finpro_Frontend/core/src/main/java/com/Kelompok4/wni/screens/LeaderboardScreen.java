
package com.Kelompok4.wni.screens;

import com.Kelompok4.wni.WNISimulatorGame;
import com.Kelompok4.wni.managers.LeaderboardClient;
import com.Kelompok4.wni.managers.LeaderboardClient.ScoreEntry;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.math.Vector2;

import java.text.NumberFormat;
import java.util.Locale;

public class LeaderboardScreen extends ScreenAdapter {

    // Ukuran virtual layar.
    private static final float WORLD_WIDTH = 1280f;
    private static final float WORLD_HEIGHT = 720f;

    // Referensi game utama.
    private final WNISimulatorGame game;

    // Kamera dan viewport.
    private final OrthographicCamera camera;
    private final FitViewport viewport;

    // Asset background.
    private final Texture backgroundTexture;

    // Untuk menggambar panel dan tombol.
    private final ShapeRenderer shapeRenderer;

    // Client untuk mengambil data backend.
    private final LeaderboardClient leaderboardClient;

    // Data leaderboard.
    private Array<ScoreEntry> scores = new Array<>();

    // Status pengambilan data.
    private boolean loading = false;
    private String errorMessage = null;

    // Input handler.
    private InputAdapter inputAdapter;

    // Status resource.
    private boolean disposed = false;

    // Posisi tombol.
    private static final float BACK_X = 100f;
    private static final float BUTTON_Y = 30f;
    private static final float BUTTON_WIDTH = 180f;
    private static final float BUTTON_HEIGHT = 55f;

    private static final float REFRESH_X = 1000f;

    public LeaderboardScreen(WNISimulatorGame game) {

        this.game = game;

        // Membuat kamera dan viewport.
        camera = new OrthographicCamera();

        viewport = new FitViewport(
            WORLD_WIDTH,
            WORLD_HEIGHT,
            camera
        );

        viewport.apply();
        camera.update();

        // Memuat background.
        backgroundTexture = new Texture(
            Gdx.files.internal("wni-simulator_background.png")
        );

        backgroundTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        // Membuat ShapeRenderer.
        shapeRenderer = new ShapeRenderer();

        // Membuat client backend.
        leaderboardClient = new LeaderboardClient();
    }

    @Override
    public void show() {

        // Mengatur input keyboard dan mouse.
        inputAdapter = new InputAdapter() {

            @Override
            public boolean keyDown(int keycode) {

                // ESC atau BACKSPACE untuk kembali.
                if (
                    keycode == Input.Keys.ESCAPE ||
                        keycode == Input.Keys.BACKSPACE
                ) {
                    returnToMainMenu();
                    return true;
                }

                // R untuk refresh leaderboard.
                if (keycode == Input.Keys.R) {
                    loadLeaderboard();
                    return true;
                }

                return false;
            }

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

                // Mengubah koordinat mouse ke koordinat game.
                Vector2 touch = new Vector2(
                    screenX,
                    screenY
                );

                viewport.unproject(touch);

                float x = touch.x;
                float y = touch.y;

                // Tombol Back.
                if (
                    contains(
                        x, y,
                        BACK_X, BUTTON_Y,
                        BUTTON_WIDTH, BUTTON_HEIGHT
                    )
                ) {
                    returnToMainMenu();
                    return true;
                }

                // Tombol Refresh.
                if (
                    contains(
                        x, y,
                        REFRESH_X, BUTTON_Y,
                        BUTTON_WIDTH, BUTTON_HEIGHT
                    )
                ) {
                    loadLeaderboard();
                    return true;
                }

                return false;
            }
        };

        Gdx.input.setInputProcessor(inputAdapter);

        // Mengambil data saat screen dibuka.
        loadLeaderboard();
    }

    // Mengambil data leaderboard dari backend.
    private void loadLeaderboard() {

        if (loading) {
            return;
        }

        loading = true;
        errorMessage = null;

        leaderboardClient.fetchScores(
            new LeaderboardClient.Callback() {

                @Override
                public void onSuccess(Array<ScoreEntry> result) {

                    if (disposed) {
                        return;
                    }

                    scores.clear();
                    scores.addAll(result);

                    loading = false;
                    errorMessage = null;
                }

                @Override
                public void onFailure(String message) {

                    if (disposed) {
                        return;
                    }

                    loading = false;
                    errorMessage = message;
                }
            }
        );
    }

    @Override
    public void render(float delta) {

        // Memperbarui viewport.
        viewport.apply();
        camera.update();

        // Membersihkan layar.
        Gdx.gl.glClearColor(
            0f, 0f, 0f, 1f
        );

        Gdx.gl.glClear(
            GL20.GL_COLOR_BUFFER_BIT
        );

        // Mengatur SpriteBatch.
        SpriteBatch batch = game.getBatch();

        batch.setProjectionMatrix(
            camera.combined
        );

        // Menggambar background.
        batch.begin();

        batch.setColor(Color.WHITE);

        batch.draw(
            backgroundTexture,
            0,
            0,
            WORLD_WIDTH,
            WORLD_HEIGHT
        );

        batch.end();

        // Mengaktifkan transparansi.
        Gdx.gl.glEnable(GL20.GL_BLEND);

        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        // Mengatur ShapeRenderer.
        shapeRenderer.setProjectionMatrix(
            camera.combined
        );

        shapeRenderer.begin(
            ShapeRenderer.ShapeType.Filled
        );

        // Overlay gelap.
        shapeRenderer.setColor(
            0f, 0f, 0f, 0.55f
        );

        shapeRenderer.rect(
            0, 0,
            WORLD_WIDTH,
            WORLD_HEIGHT
        );

        // Panel utama.
        shapeRenderer.setColor(
            0.08f, 0.10f, 0.14f, 0.94f
        );

        shapeRenderer.rect(
            100, 110,
            1080, 480
        );

        // Header tabel.
        shapeRenderer.setColor(
            0.18f, 0.22f, 0.28f, 1f
        );

        shapeRenderer.rect(
            120, 500,
            1040, 48
        );

        // Baris leaderboard.
        for (int i = 0; i < 10; i++) {

            float rowY = 462f - (i * 34f);

            if (i % 2 == 0) {
                shapeRenderer.setColor(
                    1f, 1f, 1f, 0.07f
                );
            } else {
                shapeRenderer.setColor(
                    1f, 1f, 1f, 0.025f
                );
            }

            shapeRenderer.rect(
                120,
                rowY,
                1040,
                32
            );
        }

        // Tombol Back.
        shapeRenderer.setColor(
            0.65f, 0.22f, 0.16f, 1f
        );

        shapeRenderer.rect(
            BACK_X,
            BUTTON_Y,
            BUTTON_WIDTH,
            BUTTON_HEIGHT
        );

        // Tombol Refresh.
        shapeRenderer.setColor(
            0.16f, 0.42f, 0.30f, 1f
        );

        shapeRenderer.rect(
            REFRESH_X,
            BUTTON_Y,
            BUTTON_WIDTH,
            BUTTON_HEIGHT
        );

        shapeRenderer.end();

        // Menggambar tulisan.
        drawTexts(batch);
    }

    private void drawTexts(SpriteBatch batch) {

        BitmapFont font = game.getFont();

        batch.begin();

        // Judul.
        drawCentered(
            batch,
            font,
            "LEADERBOARD",
            640,
            665,
            Color.GOLD,
            2f
        );

        drawCentered(
            batch,
            font,
            "TOP 10 PLAYERS",
            640,
            625,
            Color.WHITE,
            1.2f
        );

        // Header kolom.
        drawText(
            batch, font,
            "RANK",
            145, 520,
            Color.GOLD
        );

        drawText(
            batch, font,
            "USERNAME",
            250, 520,
            Color.GOLD
        );

        drawText(
            batch, font,
            "SCORE",
            650, 520,
            Color.GOLD
        );

        drawText(
            batch, font,
            "HIGHEST BALANCE",
            795, 520,
            Color.GOLD
        );

        drawText(
            batch, font,
            "TIME",
            1030, 520,
            Color.GOLD
        );

        // Status loading.
        if (loading) {

            drawCentered(
                batch,
                font,
                "Loading leaderboard...",
                640, 330,
                Color.WHITE,
                1.4f
            );

        } else if (errorMessage != null) {

            drawCentered(
                batch,
                font,
                "Failed to load leaderboard",
                640, 345,
                Color.RED,
                1.3f
            );

            drawCentered(
                batch,
                font,
                errorMessage,
                640, 315,
                Color.WHITE,
                0.9f
            );

        } else if (scores.size == 0) {

            drawCentered(
                batch,
                font,
                "No leaderboard data available",
                640, 330,
                Color.WHITE,
                1.2f
            );

        } else {

            // Menampilkan maksimal 10 pemain.
            int limit = Math.min(scores.size, 10);

            for (int i = 0; i < limit; i++) {

                ScoreEntry entry = scores.get(i);

                float rowY = 462f - (i * 34f);

                String rank = String.valueOf(i + 1);

                String username = entry.username;

                String score = formatNumber(
                    entry.highestScore
                );

                String balance = formatNumber(
                    entry.balance
                );

                String time = String.format(
                    Locale.US,
                    "%.1f s",
                    entry.elapsedTime
                );

                Color rowColor = i < 3
                    ? Color.GOLD
                    : Color.WHITE;

                drawText(
                    batch, font,
                    rank,
                    160, rowY + 20,
                    rowColor
                );

                drawText(
                    batch, font,
                    username,
                    250, rowY + 20,
                    Color.WHITE
                );

                drawText(
                    batch, font,
                    score,
                    650, rowY + 20,
                    Color.GOLD
                );

                drawText(
                    batch, font,
                    "Rp " + balance,
                    795, rowY + 20,
                    Color.WHITE
                );

                drawText(
                    batch, font,
                    time,
                    1030, rowY + 20,
                    Color.WHITE
                );
            }
        }

        // Tombol.
        drawCentered(
            batch,
            font,
            "BACK",
            BACK_X + BUTTON_WIDTH / 2f,
            BUTTON_Y + 35,
            Color.WHITE,
            1.1f
        );

        drawCentered(
            batch,
            font,
            "REFRESH",
            REFRESH_X + BUTTON_WIDTH / 2f,
            BUTTON_Y + 35,
            Color.WHITE,
            1.1f
        );

        // Petunjuk keyboard.
        drawCentered(
            batch,
            font,
            "Press ESC to return | Press R to refresh",
            640,
            12,
            Color.WHITE,
            0.8f
        );

        // Mengembalikan pengaturan font.
        font.getData().setScale(1f);
        font.setColor(Color.WHITE);

        batch.end();
    }

    private void drawText(
        SpriteBatch batch,
        BitmapFont font,
        String text,
        float x,
        float y,
        Color color
    ) {

        font.getData().setScale(1f);
        font.setColor(color);

        font.draw(
            batch,
            text,
            x,
            y
        );
    }

    private void drawCentered(
        SpriteBatch batch,
        BitmapFont font,
        String text,
        float centerX,
        float y,
        Color color,
        float scale
    ) {

        font.getData().setScale(scale);
        font.setColor(color);

        com.badlogic.gdx.graphics.g2d.GlyphLayout layout =
            new com.badlogic.gdx.graphics.g2d.GlyphLayout(
                font,
                text
            );

        font.draw(
            batch,
            layout,
            centerX - layout.width / 2f,
            y
        );
    }

    private String formatNumber(int number) {

        return NumberFormat.getNumberInstance(
            new Locale("id", "ID")
        ).format(number);
    }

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

    private void returnToMainMenu() {

        game.setScreen(
            new MainMenuScreen(game)
        );

        dispose();
    }

    @Override
    public void resize(int width, int height) {

        if (width <= 0 || height <= 0) {
            return;
        }

        viewport.update(
            width,
            height,
            true
        );
    }

    @Override
    public void hide() {

        InputProcessor currentProcessor =
            Gdx.input.getInputProcessor();

        if (currentProcessor == inputAdapter) {
            Gdx.input.setInputProcessor(null);
        }
    }

    @Override
    public void dispose() {

        if (disposed) {
            return;
        }

        backgroundTexture.dispose();
        shapeRenderer.dispose();

        disposed = true;
    }
}
