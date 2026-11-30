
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
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class NewGameScreen extends ScreenAdapter {

    private static final int MAX_USERNAME_LENGTH = 20;

    private final WNISimulatorGame game;
    private final PlayerDataManager playerDataManager;

    private final OrthographicCamera camera;
    private final ShapeRenderer shapeRenderer;
    private final GlyphLayout layout;

    private final BitmapFont font;

    // =====================================================
    // ASSET TEXTURE
    // =====================================================

    private Texture backgroundTexture;
    private Texture characterTexture;
    private Texture titleTexture;

    private Texture saveButtonTexture;
    private Texture startButtonTexture;
    private Texture checklistButtonTexture;
    private Texture returnButtonTexture;

    // =====================================================
    // DATA USERNAME
    // =====================================================

    private String username = "";
    private String message = "";

    private boolean inputFocused = false;
    private boolean usernameConfirmed = false;
    private boolean usernameSaved = false;

    private Color messageColor = Color.WHITE;

    // =====================================================
    // POSISI KOMPONEN
    // =====================================================

    private float panelX;
    private float panelY;
    private float panelWidth;
    private float panelHeight;

    private float inputX;
    private float inputY;
    private float inputWidth;
    private float inputHeight;

    private float checkX;
    private float checkY;
    private float checkWidth;
    private float checkHeight;

    private float saveX;
    private float saveY;
    private float saveWidth;
    private float saveHeight;

    private float startX;
    private float startY;
    private float startWidth;
    private float startHeight;

    private float backX;
    private float backY;
    private float backWidth;
    private float backHeight;

    private float titleX;
    private float titleY;
    private float titleWidth;
    private float titleHeight;

    private float characterX;
    private float characterY;
    private float characterWidth;
    private float characterHeight;

    private boolean disposed = false;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public NewGameScreen(WNISimulatorGame game) {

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

        loadAssets();

        calculateLayout(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        setInputHandler();
    }

    // =====================================================
    // LOAD ASSETS
    // =====================================================

    private void loadAssets() {

        backgroundTexture = new Texture(
            Gdx.files.internal(
                "wni-simulator_background.png"
            )
        );

        characterTexture = new Texture(
            Gdx.files.internal(
                "karakter_standar.png"
            )
        );

        titleTexture = new Texture(
            Gdx.files.internal(
                "wni-simulator_title.png"
            )
        );

        saveButtonTexture = new Texture(
            Gdx.files.internal(
                "save_button.png"
            )
        );

        startButtonTexture = new Texture(
            Gdx.files.internal(
                "start_button.png"
            )
        );

        checklistButtonTexture = new Texture(
            Gdx.files.internal(
                "checklist_button.png"
            )
        );

        returnButtonTexture = new Texture(
            Gdx.files.internal(
                "return_button.png"
            )
        );

        // Background.
        backgroundTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        // Character pixel art.
        characterTexture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        // Title.
        titleTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        // Button SAVE.
        saveButtonTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        // Button START.
        startButtonTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        // Button checklist.
        checklistButtonTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        // Button return.
        returnButtonTexture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );
    }

    // =====================================================
    // SCREEN SHOW
    // =====================================================

    @Override
    public void show() {

        Gdx.input.setInputProcessor(
            new InputAdapter() {

                @Override
                public boolean touchDown(
                    int screenX,
                    int screenY,
                    int pointer,
                    int button
                ) {

                    if (
                        button != Input.Buttons.LEFT
                    ) {
                        return false;
                    }

                    float x = screenX;

                    float y =
                        Gdx.graphics.getHeight()
                            - screenY;

                    handleTouch(x, y);

                    return true;
                }

                @Override
                public boolean keyTyped(char character) {

                    if (
                        !inputFocused
                            || usernameSaved
                    ) {
                        return false;
                    }

                    if (
                        Character.isLetterOrDigit(character)
                            || character == '_'
                            || character == '-'
                    ) {

                        if (
                            username.length()
                                < MAX_USERNAME_LENGTH
                        ) {

                            username += character;

                            resetConfirmation();
                        }

                        return true;
                    }

                    if (character == ' ') {

                        setMessage(
                            "Username tidak boleh mengandung spasi.",
                            Color.ORANGE
                        );

                        return true;
                    }

                    return false;
                }

                @Override
                public boolean keyDown(int keycode) {

                    // BACKSPACE.
                    if (
                        keycode == Input.Keys.BACKSPACE
                    ) {

                        if (
                            inputFocused
                                && !usernameSaved
                                && !username.isEmpty()
                        ) {

                            username = username.substring(
                                0,
                                username.length() - 1
                            );

                            resetConfirmation();
                        }

                        return true;
                    }

                    // ENTER.
                    if (
                        keycode == Input.Keys.ENTER
                    ) {

                        confirmUsername();

                        return true;
                    }

                    // ESCAPE.
                    if (
                        keycode == Input.Keys.ESCAPE
                    ) {

                        returnToMainMenu();

                        return true;
                    }

                    return false;
                }
            }
        );
    }

    private void setInputHandler() {

        inputFocused = false;
    }

    // =====================================================
    // HANDLE MOUSE CLICK
    // =====================================================

    private void handleTouch(
        float x,
        float y
    ) {

        // RETURN BUTTON.
        if (
            contains(
                x,
                y,
                backX,
                backY,
                backWidth,
                backHeight
            )
        ) {

            returnToMainMenu();

            return;
        }

        // USERNAME INPUT.
        if (
            contains(
                x,
                y,
                inputX,
                inputY,
                inputWidth,
                inputHeight
            )
        ) {

            if (!usernameSaved) {

                inputFocused = true;

                Gdx.input.setOnscreenKeyboardVisible(
                    true
                );

                message = "";
            }

            return;
        }

        // CHECKLIST BUTTON.
        if (
            contains(
                x,
                y,
                checkX,
                checkY,
                checkWidth,
                checkHeight
            )
        ) {

            confirmUsername();

            return;
        }

        // SAVE BUTTON.
        if (
            contains(
                x,
                y,
                saveX,
                saveY,
                saveWidth,
                saveHeight
            )
        ) {

            saveUsername();

            return;
        }

        // START BUTTON.
        if (
            contains(
                x,
                y,
                startX,
                startY,
                startWidth,
                startHeight
            )
        ) {

            startGame();
        }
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

    // =====================================================
    // CONFIRM USERNAME
    // =====================================================

    private void confirmUsername() {

        if (usernameSaved) {
            return;
        }

        String cleanUsername = username.trim();

        if (cleanUsername.isEmpty()) {

            setMessage(
                "Username tidak boleh kosong.",
                Color.ORANGE
            );

            return;
        }

        if (
            playerDataManager.isUsernameRegistered(
                cleanUsername
            )
        ) {

            setMessage(
                "Username sudah terdaftar.",
                Color.ORANGE
            );

            usernameConfirmed = false;

            return;
        }

        if (
            playerDataManager.getPlayerCount()
                >= PlayerDataManager.MAX_PLAYERS
        ) {

            setMessage(
                "Maksimal 5 pemain sudah tercapai.",
                Color.ORANGE
            );

            return;
        }

        username = cleanUsername;

        usernameConfirmed = true;

        setMessage(
            "Username berhasil dikonfirmasi.",
            Color.GREEN
        );
    }

    // =====================================================
    // SAVE USERNAME
    // =====================================================

    private void saveUsername() {

        if (usernameSaved) {
            return;
        }

        if (!usernameConfirmed) {

            setMessage(
                "Konfirmasi username terlebih dahulu.",
                Color.ORANGE
            );

            return;
        }

        boolean saved =
            playerDataManager.registerUsername(
                username
            );

        if (!saved) {

            setMessage(
                "Username gagal disimpan.",
                Color.ORANGE
            );

            usernameConfirmed = false;

            return;
        }

        usernameSaved = true;

        inputFocused = false;

        Gdx.input.setOnscreenKeyboardVisible(
            false
        );

        setMessage(
            "Username berhasil disimpan!",
            Color.GREEN
        );
    }

    // =====================================================
    // START GAME
    // =====================================================

    private void startGame() {

        if (!usernameSaved) {

            setMessage(
                "Simpan username sebelum memulai permainan.",
                Color.ORANGE
            );

            return;
        }

        Gdx.input.setOnscreenKeyboardVisible(
            false
        );

        Gdx.input.setInputProcessor(null);

        game.setScreen(
            new GameScreen(
                game,
                username
            )
        );
    }

    // =====================================================
    // RETURN TO MAIN MENU
    // =====================================================

    private void returnToMainMenu() {

        Gdx.input.setOnscreenKeyboardVisible(
            false
        );

        Gdx.input.setInputProcessor(null);

        game.setScreen(
            new MainMenuScreen(game)
        );
    }

    // =====================================================
    // RESET CONFIRMATION
    // =====================================================

    private void resetConfirmation() {

        usernameConfirmed = false;

        message = "";

        messageColor = Color.WHITE;
    }

    private void setMessage(
        String text,
        Color color
    ) {

        message = text;

        messageColor = color;
    }

    // =====================================================
    // RENDER
    // =====================================================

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

        shapeRenderer.setProjectionMatrix(
            camera.combined
        );

        game.getBatch().setProjectionMatrix(
            camera.combined
        );

        drawBackground();

        drawInterface();
    }

    // =====================================================
    // DRAW BACKGROUND
    // =====================================================

    private void drawBackground() {

        // Background image.
        game.getBatch().begin();

        game.getBatch().setColor(
            Color.WHITE
        );

        game.getBatch().draw(
            backgroundTexture,
            0f,
            0f,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        game.getBatch().end();

        // Overlay gelap.
        Gdx.gl.glEnable(
            GL20.GL_BLEND
        );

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
            0.58f
        );

        shapeRenderer.rect(
            0f,
            0f,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        // Panel input username.
        shapeRenderer.setColor(
            0.30f,
            0.45f,
            0.60f,
            0.96f
        );

        shapeRenderer.rect(
            inputX,
            inputY,
            inputWidth,
            inputHeight
        );

        shapeRenderer.end();

        // Border input.
        shapeRenderer.begin(
            ShapeRenderer.ShapeType.Line
        );

        shapeRenderer.setColor(
            0.86f,
            0.88f,
            0.90f,
            1f
        );

        shapeRenderer.rect(
            inputX,
            inputY,
            inputWidth,
            inputHeight
        );

        shapeRenderer.end();

        Gdx.gl.glDisable(
            GL20.GL_BLEND
        );
    }

    // =====================================================
    // DRAW INTERFACE
    // =====================================================

    private void drawInterface() {

        game.getBatch().begin();

        game.getBatch().setColor(
            Color.WHITE
        );

        // TITLE.
        game.getBatch().draw(
            titleTexture,
            titleX,
            titleY,
            titleWidth,
            titleHeight
        );

        // CHARACTER.
        game.getBatch().draw(
            characterTexture,
            characterX,
            characterY,
            characterWidth,
            characterHeight
        );

        // CHECKLIST BUTTON.
        game.getBatch().draw(
            checklistButtonTexture,
            checkX,
            checkY,
            checkWidth,
            checkHeight
        );

        // SAVE BUTTON.
        game.getBatch().draw(
            saveButtonTexture,
            saveX,
            saveY,
            saveWidth,
            saveHeight
        );

        // START BUTTON.
        game.getBatch().draw(
            startButtonTexture,
            startX,
            startY,
            startWidth,
            startHeight
        );

        // RETURN BUTTON.
        game.getBatch().draw(
            returnButtonTexture,
            backX,
            backY,
            backWidth,
            backHeight
        );

        // USERNAME TEXT.
        String displayedUsername =
            username.isEmpty()
                ? "Username..."
                : username;

        font.getData().setScale(
            1.35f
        );

        font.setColor(
            Color.WHITE
        );

        font.draw(
            game.getBatch(),
            displayedUsername,
            inputX + inputWidth * 0.025f,
            inputY + inputHeight * 0.62f
        );

        font.getData().setScale(
            1f
        );

        font.setColor(
            Color.WHITE
        );

        // STATUS MESSAGE.
        drawCentered(
            message,
            panelY + 25f,
            0.85f,
            messageColor
        );

        game.getBatch().end();
    }

    // =====================================================
    // DRAW CENTERED TEXT
    // =====================================================

    private void drawCentered(
        String text,
        float y,
        float scale,
        Color color
    ) {

        if (
            text == null
                || text.isEmpty()
        ) {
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
            (Gdx.graphics.getWidth()
                - layout.width) / 2f;

        font.draw(
            game.getBatch(),
            text,
            x,
            y
        );

        font.getData().setScale(
            1f
        );

        font.setColor(
            Color.WHITE
        );
    }

    // =====================================================
    // CALCULATE LAYOUT
    // =====================================================

    private void calculateLayout(
        int width,
        int height
    ) {

        // Panel digunakan sebagai referensi pesan status.
        panelWidth =
            width * 0.60f;

        panelHeight =
            height * 0.72f;

        panelX =
            width * 0.20f;

        panelY =
            height * 0.08f;

        // TITLE.
        titleWidth =
            width * 0.62f;

        titleHeight =
            titleWidth
                * titleTexture.getHeight()
                / titleTexture.getWidth();

        titleX =
            width * 0.18f;

        titleY =
            height - titleHeight;

        // CHARACTER.
        characterWidth =
            width * 0.16f;

        characterHeight =
            height * 0.61f;

        characterX =
            width * 0.015f;

        characterY =
            height * 0.045f;

        // USERNAME INPUT.
        inputWidth =
            width * 0.565f;

        inputHeight =
            height * 0.087f;

        inputX =
            width * 0.164f;

        inputY =
            height * 0.65f;

        // CHECKLIST BUTTON.
        checkWidth =
            width * 0.078f;

        checkHeight =
            height * 0.087f;

        checkX =
            width * 0.74f;

        checkY =
            inputY;

        // SAVE BUTTON.
        saveWidth =
            width * 0.252f;

        saveHeight =
            height * 0.088f;

        saveX =
            width * 0.347f;

        saveY =
            height * 0.49f;

        // START BUTTON.
        startWidth =
            saveWidth;

        startHeight =
            height * 0.088f;

        startX =
            saveX;

        startY =
            height * 0.36f;

        // RETURN BUTTON.
        backWidth =
            width * 0.10f;

        backHeight =
            height * 0.09f;

        backX =
            width * 0.90f;

        backY =
            height * 0.90f;
    }

    // =====================================================
    // RESIZE
    // =====================================================

    @Override
    public void resize(
        int width,
        int height
    ) {

        if (
            width <= 0
                || height <= 0
        ) {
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
    }

    // =====================================================
    // HIDE
    // =====================================================

    @Override
    public void hide() {

        Gdx.input.setOnscreenKeyboardVisible(
            false
        );

        Gdx.input.setInputProcessor(
            null
        );

        dispose();
    }

    // =====================================================
    // DISPOSE
    // =====================================================

    @Override
    public void dispose() {

        if (disposed) {
            return;
        }

        backgroundTexture.dispose();

        characterTexture.dispose();

        titleTexture.dispose();

        saveButtonTexture.dispose();

        startButtonTexture.dispose();

        checklistButtonTexture.dispose();

        returnButtonTexture.dispose();

        shapeRenderer.dispose();

        disposed = true;
    }
}
