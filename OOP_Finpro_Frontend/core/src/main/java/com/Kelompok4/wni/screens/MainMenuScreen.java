
package com.Kelompok4.wni.screens;

import com.Kelompok4.wni.WNISimulatorGame;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.audio.Music;

/**
 * MainMenuScreen
 *
 * Mengatur tampilan dan navigasi menu utama WNI Simulator.
 *
 * Fitur:
 * - Background menggunakan asset wni-simulator_background.png
 * - Karakter menggunakan asset karakter_dpr.png
 * - Judul menggunakan asset wni-simulator_title.png
 * - Tombol New Game, Continue, dan Leaderboard menggunakan asset gambar
 * - Navigasi menggunakan keyboard dan mouse
 */
public class MainMenuScreen extends ScreenAdapter {

    // Menghubungkan MainMenuScreen dengan game utama.
    private final WNISimulatorGame game;

    // Posisi dan ukuran tombol Leaderboard.
    private float leaderboardX;
    private float leaderboardY;
    private float leaderboardWidth;
    private float leaderboardHeight;

    // Kamera untuk mengatur tampilan menu.
    private final OrthographicCamera camera;

    // Texture untuk seluruh asset Main Menu.
    private final Texture backgroundTexture;
    private final Texture characterTexture;
    private final Texture titleTexture;
    private final Texture newGameButtonTexture;
    private final Texture continueButtonTexture;
    private final Texture leaderboardButtonTexture;
    private Music menuBGM;

    // Input handler untuk mouse dan keyboard.
    private InputAdapter inputAdapter;

    // Posisi dan ukuran asset.
    private float titleX;
    private float titleY;
    private float titleWidth;
    private float titleHeight;

    private float characterX;
    private float characterY;
    private float characterWidth;
    private float characterHeight;

    private float newGameX;
    private float newGameY;
    private float newGameWidth;
    private float newGameHeight;

    private float continueX;
    private float continueY;
    private float continueWidth;
    private float continueHeight;

    // Mencegah resource dibuang lebih dari sekali.
    private boolean disposed = false;

    /**
     * Constructor MainMenuScreen.
     *
     * Memuat seluruh asset dan menyiapkan kamera.
     */
    public MainMenuScreen(WNISimulatorGame game) {

        this.game = game;

        // Membuat kamera.
        camera = new OrthographicCamera();

        camera.setToOrtho(
            false,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        // Memuat background.
        backgroundTexture = new Texture(
            Gdx.files.internal(
                "wni-simulator_background.png"
            )
        );

        // Memuat karakter DPR.
        characterTexture = new Texture(
            Gdx.files.internal(
                "karakter_dpr.png"
            )
        );

        // Memuat asset judul.
        titleTexture = new Texture(
            Gdx.files.internal(
                "wni-simulator_title.png"
            )
        );

        // Memuat tombol New Game.
        newGameButtonTexture = new Texture(
            Gdx.files.internal(
                "NewGame_Button.png"
            )
        );

        // Memuat tombol Continue.
        continueButtonTexture = new Texture(
            Gdx.files.internal(
                "Continue_Button.png"
            )
        );

        // Memuat tombol Leaderboard.
        leaderboardButtonTexture = new Texture(
            Gdx.files.internal(
                "leaderboard_button.png"
            )
        );

        // Mengatur filter texture agar tampilan lebih halus.
        backgroundTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        characterTexture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        titleTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        newGameButtonTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        continueButtonTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        leaderboardButtonTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        // Menghitung posisi dan ukuran asset.
        calculateLayout(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        menuBGM = Gdx.audio.newMusic(
            Gdx.files.internal("audio/BGM_LayarUtama.mp3")
        );

        menuBGM.setLooping(true);
        menuBGM.setVolume(0.35f);
    }

    /**
     * Dipanggil ketika MainMenuScreen mulai ditampilkan.
     *
     * Mengatur input mouse dan keyboard.
     */
    @Override
    public void show() {
        if (menuBGM != null && !menuBGM.isPlaying()) {
            menuBGM.play();
        }

        inputAdapter = new InputAdapter() {

            /**
             * Menangani klik mouse.
             */
            @Override
            public boolean touchDown(
                int screenX,
                int screenY,
                int pointer,
                int button
            ) {

                // Hanya menerima klik kiri.
                if (button != Input.Buttons.LEFT) {
                    return false;
                }

                // Mengubah koordinat layar menjadi koordinat game.
                float x = screenX;

                float y = Gdx.graphics.getHeight()
                    - screenY;

                // Memeriksa tombol New Game.
                if (contains(
                    x,
                    y,
                    newGameX,
                    newGameY,
                    newGameWidth,
                    newGameHeight
                )) {

                    openNewGame();

                    return true;
                }

                // Memeriksa tombol Continue.
                if (contains(
                    x,
                    y,
                    continueX,
                    continueY,
                    continueWidth,
                    continueHeight
                )) {

                    openContinue();

                    return true;
                }

                // Memeriksa tombol Leaderboard.
                if (contains(
                    x,
                    y,
                    leaderboardX,
                    leaderboardY,
                    leaderboardWidth,
                    leaderboardHeight
                )) {

                    openLeaderboard();

                    return true;
                }

                return false;
            }

            /**
             * Menangani input keyboard.
             */
            @Override
            public boolean keyDown(int keycode) {

                // N atau ENTER untuk New Game.
                if (
                    keycode == Input.Keys.N
                        || keycode == Input.Keys.ENTER
                ) {

                    openNewGame();

                    return true;
                }

                // C untuk Continue.
                if (keycode == Input.Keys.C) {

                    openContinue();

                    return true;
                }

                // L untuk membuka Leaderboard.
                if (keycode == Input.Keys.L) {

                    openLeaderboard();

                    return true;
                }

                return false;
            }
        };

        // Mengaktifkan input handler.
        Gdx.input.setInputProcessor(inputAdapter);
    }

    /**
     * Menggambar tampilan Main Menu setiap frame.
     */
    @Override
    public void render(float delta) {

        // Membersihkan layar.
        Gdx.gl.glClearColor(
            0f,
            0f,
            0f,
            1f
        );

        Gdx.gl.glClear(
            GL20.GL_COLOR_BUFFER_BIT
        );

        // Memperbarui kamera.
        camera.update();

        // Mengatur projection matrix SpriteBatch.
        SpriteBatch batch = game.getBatch();

        batch.setProjectionMatrix(
            camera.combined
        );

        // Memulai proses menggambar.
        batch.begin();

        // Mengembalikan warna batch ke putih.
        batch.setColor(
            1f,
            1f,
            1f,
            1f
        );

        // 1. Menggambar background.
        batch.draw(
            backgroundTexture,
            0,
            0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        // 2. Menggambar karakter DPR.
        batch.draw(
            characterTexture,
            characterX,
            characterY,
            characterWidth,
            characterHeight
        );

        // 3. Menggambar judul WNI Simulator.
        batch.draw(
            titleTexture,
            titleX,
            titleY,
            titleWidth,
            titleHeight
        );

        // 4. Menggambar tombol New Game.
        batch.draw(
            newGameButtonTexture,
            newGameX,
            newGameY,
            newGameWidth,
            newGameHeight
        );

        // 5. Menggambar tombol Continue.
        batch.draw(
            continueButtonTexture,
            continueX,
            continueY,
            continueWidth,
            continueHeight
        );

        // 6. Menggambar tombol Leaderboard.
        batch.draw(
            leaderboardButtonTexture,
            leaderboardX,
            leaderboardY,
            leaderboardWidth,
            leaderboardHeight
        );

        // Mengakhiri proses menggambar.
        batch.end();
    }

    /**
     * Membuka NewGameScreen.
     */
    private void openNewGame() {

        game.setScreen(
            new NewGameScreen(game)
        );
    }

    /**
     * Membuka ContinueScreen.
     */
    private void openContinue() {

        game.setScreen(
            new ContinueScreen(game)
        );
    }

    /**
     * Membuka LeaderboardScreen.
     */
    private void openLeaderboard() {

        game.setScreen(
            new LeaderboardScreen(game)
        );
    }

    /**
     * Memeriksa apakah posisi klik berada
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
     * Mengatur posisi dan ukuran asset
     * berdasarkan ukuran window.
     */
    private void calculateLayout(
        int width,
        int height
    ) {

        // ---------------------------------
        // TITLE
        // ---------------------------------

        // Lebar judul sekitar 81% lebar layar.
        titleWidth = width * 0.81f;

        // Menjaga rasio asli asset judul.
        titleHeight = titleWidth
            * titleTexture.getHeight()
            / titleTexture.getWidth();

        // Posisi judul di bagian atas layar.
        titleX = (width - titleWidth) / 2f;

        titleY = height * 0.63f;


        // ---------------------------------
        // CHARACTER
        // ---------------------------------

        // Ukuran karakter sekitar 8% lebar layar.
        characterWidth = width * 0.08f;

        // Menjaga rasio asli karakter.
        characterHeight = characterWidth
            * characterTexture.getHeight()
            / characterTexture.getWidth();

        // Posisi karakter di kiri bawah.
        characterX = width * 0.12f;

        characterY = height * 0.045f;


        // ---------------------------------
        // BUTTON SIZE
        // ---------------------------------

        // Menentukan satu ukuran standar
        // untuk ketiga tombol.
        newGameWidth = width * 0.30f;

        // Tinggi standar dihitung dari rasio asset New Game.
        newGameHeight = newGameWidth
            * newGameButtonTexture.getHeight()
            / newGameButtonTexture.getWidth();


        // ---------------------------------
        // NEW GAME BUTTON
        // ---------------------------------

        newGameX = (width - newGameWidth) / 2f;

        newGameY = height * 0.385f;


        // ---------------------------------
        // CONTINUE BUTTON
        // ---------------------------------

        // Menggunakan ukuran standar yang sama.
        continueWidth = newGameWidth;

        continueHeight = newGameHeight;

        continueX = (width - continueWidth) / 2f;

        continueY = height * 0.245f;


        // ---------------------------------
        // LEADERBOARD BUTTON
        // ---------------------------------

        // Menggunakan ukuran standar yang sama.
        leaderboardWidth = newGameWidth;

        leaderboardHeight = newGameHeight;

        leaderboardX = (width - leaderboardWidth) / 2f;

        // Posisi tetap 10% dari bawah layar.
        leaderboardY = height * 0.10f;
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

        // Memperbarui kamera.
        camera.setToOrtho(
            false,
            width,
            height
        );

        camera.update();

        // Menghitung ulang posisi asset.
        calculateLayout(
            width,
            height
        );
    }

    /**
     * Melepaskan input handler ketika
     * MainMenuScreen tidak lagi ditampilkan.
     */
    @Override
    public void hide() {

        InputProcessor currentProcessor =
            Gdx.input.getInputProcessor();

        // Hanya melepaskan input handler
        // milik MainMenuScreen.
        if (currentProcessor == inputAdapter) {

            Gdx.input.setInputProcessor(null);
        }

        if (menuBGM != null) {
            menuBGM.stop();
        }
    }

    /**
     * Membersihkan seluruh texture.
     */
    @Override
    public void dispose() {

        if (disposed) {
            return;
        }

        backgroundTexture.dispose();

        characterTexture.dispose();

        titleTexture.dispose();

        newGameButtonTexture.dispose();

        continueButtonTexture.dispose();

        if (menuBGM != null) {
            menuBGM.dispose();
            menuBGM = null;
        }

        // Membebaskan memori asset Leaderboard.
        leaderboardButtonTexture.dispose();

        disposed = true;
    }
}
