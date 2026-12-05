
package com.Kelompok4.wni.screens;

import com.Kelompok4.wni.*;
import com.Kelompok4.wni.entities.FallingObject;
import com.Kelompok4.wni.entities.Player;
import com.Kelompok4.wni.factory.ObjectFactory;
import com.Kelompok4.wni.game.GameController;
import com.Kelompok4.wni.game.GameState;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.Kelompok4.wni.managers.PlayerDataManager;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Color;
import com.Kelompok4.wni.commands.GameInputHandler;

import com.badlogic.gdx.audio.Music;

import com.Kelompok4.wni.managers.LeaderboardClient;

import com.Kelompok4.wni.managers.ScoreObserver;
import java.text.NumberFormat;

import java.util.Locale;

public class GameScreen extends ScreenAdapter implements ScoreObserver {

    private static final float PLAYER_DRAW_WIDTH = 150f;
    private static final float PLAYER_DRAW_HEIGHT = 300f;

    private static final float OBJECT_DRAW_WIDTH = 95f;
    private static final float OBJECT_DRAW_HEIGHT = 55f;

    private final LeaderboardClient leaderboardClient;
    private boolean scoreSubmissionAttempted = false;

    // Mengelola Background Music Gameplay.
    private Music gameplayBGM;

    // Data HUD yang diperbarui melalui Observer Pattern.
    private String observedFormattedBalance = "Rp 500.000";
    private int observedScore = 0;
    private boolean observedGameOver = false;

    private final WNISimulatorGame game;
    private final OrthographicCamera camera;
    private final GlyphLayout layout;
    private final GameController controller;

    // Mengelola input keyboard menggunakan Command Pattern.
    private final GameInputHandler inputHandler;

    private ShapeRenderer shapeRenderer;

    // Mengelola penyimpanan data pemain.
    private final PlayerDataManager playerDataManager;

    // Menyimpan username pemain yang sedang bermain.
    private final String username;

    // Menandai apakah permainan dihentikan oleh lifecycle aplikasi.
    private boolean pausedByLifecycle = false;

    private Texture backgroundTexture;
    private Texture standardCharacterTexture;

    private Texture salaryTexture;
    private Texture bonusTexture;
    private Texture taxTexture;
    private Texture judolTexture;

    // Asset tampilan Game Over.
    private Texture gameOverTexture;

    // Asset tombol Leaderboard.
    private Texture leaderboardButtonTexture;

    // Posisi dan ukuran tombol Leaderboard.
    private float leaderboardButtonX;
    private float leaderboardButtonY;
    private float leaderboardButtonWidth;
    private float leaderboardButtonHeight;

    private boolean showHitboxes = false;

    private boolean disposed;


    public GameScreen(WNISimulatorGame game, String username) {

        this.game = game;
        this.username = username;

        // Memuat Background Music Gameplay.
        gameplayBGM = Gdx.audio.newMusic(
            Gdx.files.internal("audio/BGM_Gameplay.mp3")
        );

        gameplayBGM.setLooping(true);
        gameplayBGM.setVolume(0.35f);

        shapeRenderer = new ShapeRenderer();

        // Membuat pengelola data pemain.
        playerDataManager = new PlayerDataManager();

        leaderboardClient = new LeaderboardClient();

        // Membuat GameController.
        controller = new GameController(new ObjectFactory());

        // Mendaftarkan GameScreen sebagai observer.
        controller.getScoreManager().addObserver(this);

        // Mengambil waktu permainan yang pernah disimpan.
        float savedElapsedTime =
            playerDataManager.getElapsedTime(username);

        // Mengembalikan waktu permainan sebelumnya.
        controller.restoreElapsedTime(savedElapsedTime);

        int savedBalance = playerDataManager.getBalance(username);
        int savedHighestBalance = playerDataManager.getHighestBalance(username);
        int savedScore = playerDataManager.getScore(username);
        controller.restoreBalanceAndScore(savedBalance, savedHighestBalance, savedScore);

        // Membuat Player.
        controller.setPlayer(
            new Player(Gdx.graphics.getWidth())
        );

        // Membuat pengelola input menggunakan Command Pattern.
        inputHandler = new GameInputHandler(
            controller,
            controller.getPlayer()
        );

        // Mengatur kamera.
        camera = new OrthographicCamera();

        camera.setToOrtho(
            false,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        layout = new GlyphLayout();

        // Memuat seluruh asset gameplay.
        backgroundTexture =
            loadTexture("wni-simulator_background.png");

        standardCharacterTexture =
            loadTexture("karakter_standar.png");

        salaryTexture =
            loadTexture("objek_50K.png");

        bonusTexture =
            loadTexture("objek_100K.png");

        taxTexture =
            loadTexture("objek_tax.png");

        judolTexture =
            loadTexture("objek_judol.png");

        // Memuat asset Game Over.
        gameOverTexture =
            loadTexture("gameover.png");

        // Memuat asset tombol Leaderboard.
        leaderboardButtonTexture =
            loadTexture("leaderboard_button.png");
    }

    private void updateGameplayMusic() {

        GameState currentState = controller.getGameState();

        if (currentState == GameState.PLAYING) {

            if (!gameplayBGM.isPlaying()) {
                gameplayBGM.play();
            }

        } else if (currentState == GameState.PAUSED) {

            if (gameplayBGM.isPlaying()) {
                gameplayBGM.pause();
            }

        } else if (currentState == GameState.GAME_OVER) {

            if (gameplayBGM.isPlaying()) {
                gameplayBGM.stop();
            }
        }
    }


    private Texture loadTexture(String fileName) {

        Texture texture = new Texture(
            Gdx.files.internal(fileName)
        );

        texture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        return texture;
    }

    @Override
    public void render(float delta) {

        if (handleInput(delta)) {
            return;
        }

        // Memperbarui logika permainan.
        controller.update(
            delta,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
        updateGameplayMusic();

        // Mengatur ulang status pengiriman ketika permainan dimulai kembali.
        if (controller.getGameState() == GameState.PLAYING) {
            scoreSubmissionAttempted = false;
        }

        // Mengirim hasil permainan ketika Game Over.
        if (
            controller.getGameState() == GameState.GAME_OVER
                && !scoreSubmissionAttempted
        ) {
            submitFinalScore();
        }

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();

        SpriteBatch batch = game.getBatch();

        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        drawBackground(batch);

        // Menampilkan tampilan khusus ketika Game Over.
        if (controller.getGameState() == GameState.GAME_OVER) {

            drawGameOver(batch);

        } else {

            // Menampilkan objek dan karakter selama gameplay.
            drawFallingObjects(batch);

            drawPlayer(batch);
        }

        drawHud(batch);

        // Menampilkan tombol Leaderboard ketika Game Over.
        if (controller.getGameState() == GameState.GAME_OVER) {
            drawLeaderboardButton(batch);
        }

        batch.end();

        // Hitbox hanya ditampilkan selama gameplay.
        if (
            showHitboxes
                && controller.getGameState() != GameState.GAME_OVER
        ) {
            drawHitboxes();
        }
    }


    // Menyimpan progress permainan pemain.
    private void saveProgress() {
        if (username == null || username.trim().isEmpty()) {
            return;
        }

        if (controller.getGameState() == GameState.GAME_OVER) {
            playerDataManager.saveElapsedTime(username, 0f);
            playerDataManager.saveBalanceAndScore(username, 500000, 0);
            playerDataManager.saveHighestBalance(username, 500000);
            Gdx.app.log("GameScreen", "Game Over. Progress waktu, saldo, dan skor direset.");
            return;
        }

        boolean savedTime = playerDataManager.saveElapsedTime(
            username,
            controller.getElapsedTime()
        );
        boolean savedStats = playerDataManager.saveBalanceAndScore(
            username,
            controller.getBalance(),
            controller.getScore()
        );
        boolean savedHighestBalance = playerDataManager.saveHighestBalance(
            username,
            controller.getHighestBalance()
        );

        if (!savedTime || !savedStats || !savedHighestBalance) {
            Gdx.app.error("GameScreen", "Gagal menyimpan progress permainan.");
        }
    }

    private boolean handleInput(float delta) {

        // Menyerahkan input keyboard kepada GameInputHandler.
        inputHandler.handleInput(delta);

        // Kembali ke Main Menu.
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {

            saveProgress();

            game.setScreen(new MainMenuScreen(game));

            return true;
        }

        // Menampilkan atau menyembunyikan hitbox.
        if (Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            showHitboxes = !showHitboxes;
        }

        // Mendeteksi klik tombol Leaderboard ketika Game Over.
        if (
            controller.getGameState() == GameState.GAME_OVER
                && Gdx.input.justTouched()
        ) {

            float screenX = Gdx.input.getX();

            float screenY =
                Gdx.graphics.getHeight() - Gdx.input.getY();

            // Memeriksa apakah klik berada di dalam area tombol.
            if (
                screenX >= leaderboardButtonX
                    && screenX <= leaderboardButtonX + leaderboardButtonWidth
                    && screenY >= leaderboardButtonY
                    && screenY <= leaderboardButtonY + leaderboardButtonHeight
            ) {

                game.setScreen(new LeaderboardScreen(game));

                return true;
            }
        }

        return false;
    }


    private void drawBackground(SpriteBatch batch) {

        batch.draw(
            backgroundTexture,
            0f,
            0f,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
    }

    // Menggambar asset Game Over.
    private void drawGameOver(SpriteBatch batch) {

        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        // Lebar asset sebesar 75% dari lebar layar.
        float imageWidth = screenWidth * 0.75f;

        // Menghitung tinggi berdasarkan rasio asli gambar.
        float imageHeight =
            imageWidth *
                gameOverTexture.getHeight() /
                gameOverTexture.getWidth();

        // Posisi horizontal tepat di tengah layar.
        float x = (screenWidth - imageWidth) / 2f;

        // Posisi bawah gambar sebesar 15% dari tinggi layar.
        float y = screenHeight * 0.15f;

        batch.draw(
            gameOverTexture,
            x,
            y,
            imageWidth,
            imageHeight
        );
    }

    // Menggambar tombol Leaderboard.
    private void drawLeaderboardButton(SpriteBatch batch) {

        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        // Ukuran tombol sama dengan New Game dan Continue.
        leaderboardButtonWidth = screenWidth * 0.30f;

        // Mempertahankan rasio asli asset.
        leaderboardButtonHeight =
            leaderboardButtonWidth
                * leaderboardButtonTexture.getHeight()
                / leaderboardButtonTexture.getWidth();

        // Posisi tengah horizontal.
        leaderboardButtonX =
            (screenWidth - leaderboardButtonWidth) / 2f;

        // Posisi 10% dari bawah layar.
        leaderboardButtonY = screenHeight * 0.10f;

        batch.draw(
            leaderboardButtonTexture,
            leaderboardButtonX,
            leaderboardButtonY,
            leaderboardButtonWidth,
            leaderboardButtonHeight
        );
    }

    private void drawPlayer(SpriteBatch batch) {

        Player player = controller.getPlayer();

        if (player == null) {
            return;
        }

        float x =
            player.getBounds().x
                + player.getBounds().width / 2f
                - PLAYER_DRAW_WIDTH / 2f;

        float y = player.getBounds().y - 45f;

        batch.draw(
            standardCharacterTexture,
            x,
            y,
            PLAYER_DRAW_WIDTH,
            PLAYER_DRAW_HEIGHT
        );
    }

    private void drawFallingObjects(SpriteBatch batch) {

        for (
            FallingObject object :
            controller.getFallingObjects()
        ) {

            Texture texture =
                getObjectTexture(object.getType());

            if (texture == null) {
                continue;
            }

            float x =
                object.getBounds().x
                    + object.getBounds().width / 2f
                    - OBJECT_DRAW_WIDTH / 2f;

            float y =
                object.getBounds().y
                    + object.getBounds().height / 2f
                    - OBJECT_DRAW_HEIGHT / 2f;

            batch.draw(
                texture,
                x,
                y,
                OBJECT_DRAW_WIDTH,
                OBJECT_DRAW_HEIGHT
            );
        }
    }

    private Texture getObjectTexture(FallingObject.Type type) {

        if (type == null) {
            return null;
        }

        switch (type) {

            case SALARY:
                return salaryTexture;

            case BONUS:
                return bonusTexture;

            case TAX:
                return taxTexture;

            case JUDOL:
                return judolTexture;

            default:
                return null;
        }
    }

    private void drawHud(SpriteBatch batch) {

        float width = Gdx.graphics.getWidth();

        float height = Gdx.graphics.getHeight();

        // Tampilan Game Over.
        if (observedGameOver ||
            controller.getGameState() == GameState.GAME_OVER) {

            drawCentered(
                batch,
                "Tekan R untuk bermain kembali",
                height * 0.10f,
                1.1f
            );

            drawCentered(
                batch,
                "Saldo akhir: " + observedFormattedBalance,
                height * 0.06f,
                1f
            );
        }

        // HUD gameplay.
        else {

            // Informasi saldo.
            drawText(
                batch,
                "Saldo: " + observedFormattedBalance,
                20f,
                height - 25f,
                1.15f
            );

            // Informasi skor.
            drawText(
                batch,
                "Objek tertangkap: " + observedScore,
                20f,
                height - 55f,
                1f
            );

            // Informasi waktu.
            String time = String.format(
                Locale.US,
                "%.1f",
                controller.getElapsedTime()
            );

            drawText(
                batch,
                "Waktu: " + time + " detik",
                width - 190f,
                height - 25f,
                1f
            );

            drawCentered(
                batch,
                "P: Pause   |   ESC: Menu",
                height - 55f,
                0.9f
            );

            // Tampilan Pause.
            if (controller.getGameState() == GameState.PAUSED) {

                drawCentered(
                    batch,
                    "PAUSED",
                    height * 0.55f,
                    2.2f
                );

                drawCentered(
                    batch,
                    "Tekan P untuk melanjutkan",
                    height * 0.48f,
                    1.1f
                );
            }
        }
    }

    private void drawText(
        SpriteBatch batch,
        String text,
        float x,
        float y,
        float scale
    ) {

        BitmapFont font = game.getFont();

        font.getData().setScale(scale);

        font.setColor(
            com.badlogic.gdx.graphics.Color.WHITE
        );

        font.draw(batch, text, x, y);

        font.getData().setScale(1f);
    }

    private void drawCentered(
        SpriteBatch batch,
        String text,
        float y,
        float scale
    ) {

        BitmapFont font = game.getFont();

        font.getData().setScale(scale);

        font.setColor(
            com.badlogic.gdx.graphics.Color.WHITE
        );

        layout.setText(font, text);

        float x =
            (Gdx.graphics.getWidth() - layout.width) / 2f;

        font.draw(batch, text, x, y);

        font.getData().setScale(1f);
    }

    // Menerima notifikasi perubahan saldo dan skor dari ScoreManager.
    @Override
    public void onScoreUpdated(
        int newBalance,
        int newScore,
        boolean isGameOver
    ) {
        NumberFormat format =
            NumberFormat.getInstance(new Locale("id", "ID"));

        observedFormattedBalance = "Rp " + format.format(newBalance);
        observedScore = newScore;
        observedGameOver = isGameOver;
    }

    @Override
    public void resize(int width, int height) {

        if (width <= 0 || height <= 0) {
            return;
        }

        camera.setToOrtho(false, width, height);

        camera.update();

        if (controller.getPlayer() != null) {

            controller.getPlayer().resize(width);
        }
    }

    // Menghentikan gameplay ketika aplikasi masuk ke background.
    @Override
    public void pause() {

        // Menyimpan progress sebelum aplikasi masuk background.
        saveProgress();

        // Mencatat apakah permainan sedang berjalan.
        pausedByLifecycle =
            controller.getGameState() == GameState.PLAYING;

        // Menghentikan permainan sementara.
        controller.pause();

        if (gameplayBGM != null && gameplayBGM.isPlaying()) {
            gameplayBGM.pause();
        }
    }

    @Override
    public void resume() {

        // Melanjutkan permainan hanya jika sebelumnya
        // dihentikan oleh lifecycle aplikasi.
        if (pausedByLifecycle) {

            controller.resume();

            pausedByLifecycle = false;
        }
    }

    @Override
    public void hide() {

        dispose();
    }

    @Override
    public void dispose() {

        if (disposed) {
            return;
        }
        // Melepaskan observer ketika GameScreen tidak digunakan lagi.
        controller.getScoreManager().removeObserver(this);

        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }

        if (standardCharacterTexture != null) {
            standardCharacterTexture.dispose();
        }

        if (salaryTexture != null) {
            salaryTexture.dispose();
        }

        if (bonusTexture != null) {
            bonusTexture.dispose();
        }

        if (taxTexture != null) {
            taxTexture.dispose();
        }

        if (judolTexture != null) {
            judolTexture.dispose();
        }

        // Membebaskan memori asset Game Over.
        if (gameOverTexture != null) {
            gameOverTexture.dispose();
        }

        // Membebaskan memori asset tombol Leaderboard.
        if (leaderboardButtonTexture != null) {
            leaderboardButtonTexture.dispose();
        }

        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }

        if (gameplayBGM != null) {
            gameplayBGM.dispose();
        }

        // Membersihkan resource milik GameController.
        controller.dispose();

        disposed = true;
    }

    private void submitFinalScore() {

        if (username == null || username.trim().isEmpty()) {
            Gdx.app.error(
                "Leaderboard",
                "Username tidak tersedia."
            );
            return;
        }

        // Mencegah pengiriman berulang setiap frame.
        scoreSubmissionAttempted = true;

        leaderboardClient.submitScore(
            username,
            controller.getScore(),
            controller.getHighestBalance(),
            controller.getElapsedTime(),

            new LeaderboardClient.SubmitCallback() {

                @Override
                public void onSuccess(String response) {
                    Gdx.app.log(
                        "Leaderboard",
                        "Skor berhasil dikirim: " + response
                    );
                }

                @Override
                public void onFailure(String message) {
                    Gdx.app.error(
                        "Leaderboard",
                        "Gagal mengirim skor: " + message
                    );
                }
            }
        );
    }

    private void drawHitboxes() {

        shapeRenderer.setProjectionMatrix(camera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

        // Hitbox Player (Merah)
        shapeRenderer.setColor(Color.RED);

        Player player = controller.getPlayer();

        if (player != null) {
            shapeRenderer.rect(
                player.getBounds().x,
                player.getBounds().y,
                player.getBounds().width,
                player.getBounds().height
            );
        }

        // Hitbox FallingObject (Hijau)
        shapeRenderer.setColor(Color.GREEN);

        for (FallingObject object : controller.getFallingObjects()) {

            shapeRenderer.rect(
                object.getBounds().x,
                object.getBounds().y,
                object.getBounds().width,
                object.getBounds().height
            );
        }

        shapeRenderer.end();
    }
}
