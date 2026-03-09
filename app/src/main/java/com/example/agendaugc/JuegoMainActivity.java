package com.example.agendaugc;

import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Random;


 //tablero[][] = estado lógico (valores numéricos)*
//fichasUI[][] = estado visual (TextViews + posición + valor)

public class JuegoMainActivity extends AppCompatActivity {

    private static final int N = 4; //4x4
    private FrameLayout boardContainer, tileLayer; // contenedor general + capa donde dibujamos fichas (TextViews)
    private GridLayout gridBackground;             // fondo con las celdas vacías

    private TextView txtScore, txtBest, txtMoves, txtTime;
    private Button btnUndo, btnRestartSmall;


    private final Random random = new Random();
    private GestureDetector gestureDetector;


    private int[][] tablero = new int[N][N]; // vacio
    private int score = 0;
    private int best = 0;
    private int moves = 0;


    private int cellSizePx; // tamaño en px de cada celda
    private int gapPx;      // separación entre celdas


    private final Handler timerHandler = new Handler(Looper.getMainLooper()); //actualiza tiempo cada segundo y hilo para cambiar el text(looper)
    private long startTimeMs; // marca de inicio para calcular elapsed

    private enum TimerMode { COUNT_UP, COUNTDOWN }//modo de timeoi
    private TimerMode timerMode = TimerMode.COUNT_UP;
    private static final long COUNTDOWN_5_MIN_MS = 5L * 60L * 1000L; //cuenta atrás por 5 min x1min(60seg)x1seg(1000Lmiliseg)
    private long countdownTotalMs = COUNTDOWN_5_MIN_MS;
    private final Ficha[][] fichasUI = new Ficha[N][N]; //guarda objeto Ficha por celda
    private final Deque<GameState> undoStack = new ArrayDeque<>(); //guarda historial de estados UNDO
    private FrameLayout overlay; //para mostrar si win o no
    private TextView overlayTitle, overlaySubtitle;
    private Button btnOverlayRestart, btnOverlayContinue;
    private boolean winShown = false; // para no mostrar WIN infinitas veces
    private SharedPreferences prefs;//para guardar la mejor puntuación
    private static final int BTN_UNDO_LIMIT = 2;//límitee de volver atrás UNDO
    private int btnUndoUses = 0;
    private FrameLayout overlayTimeMode;
    private LinearLayout timeModeCard;
    private Button btnModeCountUp, btnModeCountdown;
    private boolean timeModeChosen = false; //si ya ha elegido tiempo o no

    //modelos de clases internas::::

    private static class Ficha {
        //le paso el numero qie tiene, la posicion actual, y el textview que se anima y se dibuja
        int value, row, col;
        TextView view;

        Ficha(int value, int row, int col, TextView view) {
            this.value = value;
            this.row = row;
            this.col = col;
            this.view = view;
        }
    }
         //esta clase guarda los datos importantes para volver atrás,
        //private final Deque<GameState> undoStack = new ArrayDeque<>();
        //lo ultimo que guardo es lo ultimo que recupero
    private static class GameState {
        int[][] tablero;
        int score;
        int moves;
        long elapsedMs;
        boolean winShown;

        TimerMode timerMode;
        long countdownTotalMs;

        GameState(int[][] tablero, int score, int moves, long elapsedMs, boolean winShown,
                  TimerMode timerMode, long countdownTotalMs) {
            this.tablero = tablero;
            this.score = score;//puntuacion actual
            this.moves = moves;//num movimientos
            this.elapsedMs = elapsedMs;//tiempo para no perder ni sumar tiempo
            this.winShown = winShown;//saber si mostro el mensaje win
            this.timerMode = timerMode;//que el tiempo siga igual hacia arriba o hacia abajo
            this.countdownTotalMs = countdownTotalMs; //lo mismo si esque va hacia atrás
        }
    }

    private enum Direction { LEFT, RIGHT, UP, DOWN }


    //solo describe como debe moverse una ficha idicanco origen, destino, si participa en la fusión o no
    private static class AnimMovimiento {
        Ficha ficha;
        int fromRow, fromCol, toRow, toCol;
        boolean merged;
        boolean survivor;
        int newValue;

        AnimMovimiento(Ficha ficha, int fromRow, int fromCol, int toRow, int toCol,
                       boolean merged, boolean survivor, int newValue) {
            this.ficha = ficha;
            this.fromRow = fromRow; this.fromCol = fromCol;
            this.toRow = toRow;     this.toCol = toCol;
            this.merged = merged;
            this.survivor = survivor;
            this.newValue = newValue;
        }

        //true si realmente cambia de celda
        boolean reallyMoves() {
            return fromRow != toRow || fromCol != toCol;
        }
    }

    //referencia para extraer una línea
    private static class FichaRef {
        Ficha ficha;
        int value;
        int linePos;

        FichaRef(Ficha ficha, int value, int linePos) {
            this.ficha = ficha;
            this.value = value;
            this.linePos = linePos;
        }
    }

//agrupa el resultado final del tabletro
    private static class PlanMovimiento {
        int[][] nuevoTablero;
        List<AnimMovimiento> animaciones;//ordenes de movimiento
        int scoreGain; //puntos que ganas en esa jugada
        boolean moved;//si cambio algo o no

        PlanMovimiento(int[][] nuevoTablero, List<AnimMovimiento> animaciones, int scoreGain, boolean moved) {
            this.nuevoTablero = nuevoTablero;
            this.animaciones = animaciones;
            this.scoreGain = scoreGain;
            this.moved = moved;
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2048);

        //vista
        boardContainer = findViewById(R.id.boardContainer);
        gridBackground = findViewById(R.id.gridBackground);
        tileLayer = findViewById(R.id.tileLayer);

        txtScore = findViewById(R.id.txtScore);
        txtBest  = findViewById(R.id.txtBest);
        txtMoves = findViewById(R.id.txtMoves);
        txtTime  = findViewById(R.id.txtTime);

        btnUndo = findViewById(R.id.btnUndo);
        btnRestartSmall = findViewById(R.id.btnRestartSmall);

        //overlaygano o pierdo
        overlay = findViewById(R.id.overlay);
        overlayTitle = findViewById(R.id.overlayTitle);
        overlaySubtitle = findViewById(R.id.overlaySubtitle);
        btnOverlayRestart = findViewById(R.id.btnOverlayRestart);
        btnOverlayContinue = findViewById(R.id.btnOverlayContinue);

        // boton para resetear el juego y preguntar que tipo de tiempo quiere
        btnOverlayRestart.setOnClickListener(v -> {
            showTimeModeOverlay();
        });

        //si pulsa continuar el jeugo sigue
        btnOverlayContinue.setOnClickListener(v -> hideOverlay());

        //para elegir el tiempo
        overlayTimeMode = findViewById(R.id.overlayTimeMode);
        timeModeCard = findViewById(R.id.timeModeCard);
        btnModeCountUp = findViewById(R.id.btnModeCountUp);
        btnModeCountdown = findViewById(R.id.btnModeCountdown);

        //bloquear al rededor hasta que eliga una opción
        overlayTimeMode.setOnClickListener(v -> { /* no cerrar */ });

        //boton para ir hacia arriba de timepo
        btnModeCountUp.setOnClickListener(v -> {
            timerMode = TimerMode.COUNT_UP;
            timeModeChosen = true;
            hideTimeModeOverlay();
            resetGame();
        });

        //boton para ir hacia atrás en en el tiemipo 5min
        btnModeCountdown.setOnClickListener(v -> {
            timerMode = TimerMode.COUNTDOWN;
            countdownTotalMs = COUNTDOWN_5_MIN_MS;
            timeModeChosen = true;
            hideTimeModeOverlay();
            resetGame();
        });

        //busca la mejor puntacion guardada
        prefs = getSharedPreferences("game2048_prefs", MODE_PRIVATE);
        best = prefs.getInt("best_score", 0);

        gestureDetector = new GestureDetector(this, new GestureListener());

        //boton para volver atras 2 usos
        btnUndo.setOnClickListener(v -> {
            if (btnUndoUses >= BTN_UNDO_LIMIT) {
                updateBtnUndoState();
                return;
            }
            btnUndoUses++;
            updateBtnUndoState();
            undo();
        });

        //boton reinicio
        btnRestartSmall.setOnClickListener(v -> showTimeModeOverlay());

        //medir tablero y arrancar (cuando ya tiene width/height)
        boardContainer.post(() -> {
            setupBoardUI();
            showTimeModeOverlay(); // al entrar: bloquear hasta elegir modo
        });
    }

//overlay de tiempo
    private void showTimeModeOverlay() {
        hideOverlay();
        timeModeChosen = false;

        overlayTimeMode.setVisibility(View.VISIBLE);
        overlayTimeMode.setAlpha(0f);
        overlayTimeMode.animate().alpha(1f).setDuration(140).start();

        //animacionn pop en la tarjeta
        timeModeCard.setScaleX(0.85f);//pequeña
        timeModeCard.setScaleY(0.85f);
        timeModeCard.setAlpha(0f);//transparente
        timeModeCard.animate() //crea la animación directa
                .alpha(1f)
                .scaleX(1f).scaleY(1f)//defino el estado final
                .setDuration(200)
                .setInterpolator(new AccelerateDecelerateInterpolator())//despacio,acelera,despacio
                .start();
    }

    private void hideTimeModeOverlay() {
        overlayTimeMode.setVisibility(View.GONE);//ocultar el overlay del tiempo

    }
//comprueba si el overlay de selección de tiempo está visible para bloquear la interacción
    private boolean isTimeModeOverlayVisible() {
        return overlayTimeMode != null && overlayTimeMode.getVisibility() == View.VISIBLE;
    }
    //overlay winlose
    private void showOverlay(String title, String subtitle, boolean showContinue) {
        overlayTitle.setText(title);
        overlaySubtitle.setText(subtitle);
        btnOverlayContinue.setVisibility(showContinue ? View.VISIBLE : View.GONE);//puede seguir jugando, si gano,si no no.

        overlay.setAlpha(0f);//de invisible a visivble
        overlay.setVisibility(View.VISIBLE);
        overlay.animate().alpha(1f).setDuration(180).start();
    }

    private void hideOverlay() {
        overlay.setVisibility(View.GONE);//oculta el overlay de WIN / GAME OVER
    }

    private boolean isOverlayVisible() {
        //saber is el overwin/lose esta visible(true) o no
        return overlay != null && overlay.getVisibility() == View.VISIBLE;
    }

    private boolean has2048() {
        //busca si hay el num 2048
        for (int r = 0; r < N; r++)
            for (int c = 0; c < N; c++)
                if (tablero[r][c] == 2048) return true;
        return false;
    }

    private boolean hasMovesAvailable() {
        // si hay huecos no has perdido añun
        for (int r = 0; r < N; r++)
            for (int c = 0; c < N; c++)
                if (tablero[r][c] == 0) return true;

        //si hay fichas iguales ue se pueden sumar
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                int v = tablero[r][c];
                if (r + 1 < N && tablero[r + 1][c] == v) return true;
                if (c + 1 < N && tablero[r][c + 1] == v) return true;
            }
        }
        return false;
    }
    //construimos el tablero
    private void setupBoardUI() {
        gapPx = dp(8);//separación enctre casillas

        int boardW = Math.min(boardContainer.getWidth(), dp(250));//ancho total

        cellSizePx = (boardW - gapPx * (N - 1)) / N;//calcular tamaño de la celda

        gridBackground.removeAllViews();//evitar duplicados eliminar fondo anterior
        gridBackground.setRowCount(N);
        gridBackground.setColumnCount(N);//define estructura 4x4

        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                View cell = new View(this);
                cell.setBackgroundResource(R.drawable.cell_empty);//hueco vacío

                GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                        GridLayout.spec(r), GridLayout.spec(c) //posicionar cada celda en la cuadrícula
                );
                lp.width = cellSizePx;
                lp.height = cellSizePx;//para que sean cuadradas y mismo tamaño

                lp.setMargins(0, 0,
                        c == N - 1 ? 0 : gapPx,
                        r == N - 1 ? 0 : gapPx);//margenes entre celdas

                gridBackground.addView(cell, lp);//añadir la celda al grid
            }
        }

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(boardW, boardW);//se hace el cuadrado
        gridBackground.setLayoutParams(lp);//fondo
        tileLayer.setLayoutParams(lp);//capa de fichas
    }

    private void updateBtnUndoState() {
        if (btnUndoUses >= BTN_UNDO_LIMIT) {
            btnUndo.setEnabled(false);//deja de funcionar si se paso del límite
            btnUndo.setAlpha(0.45f);
        } else {
            btnUndo.setEnabled(true);
            btnUndo.setAlpha(1f);
        }
    }

    private void startTimerFresh() {
        startTimeMs = System.currentTimeMillis(); //guarda la h actual
        timerHandler.removeCallbacks(timerRunnable);//elimina la hora que este en ese momento
        timerHandler.post(timerRunnable);//para que se llame cada vez y se actualixe cada vez
        updateTimeLabelNow();//actualiza el Text view
    }

    private long elapsedMs() { //tiempo transcurrido desde que empezó el timer
        return System.currentTimeMillis() - startTimeMs;
    }
//restaurar tiempo
    private void setElapsedMs(long ms) {
        startTimeMs = System.currentTimeMillis() - ms; //ini = ahora - tiempo transcurrido
        timerHandler.removeCallbacks(timerRunnable);
        timerHandler.post(timerRunnable);
        updateTimeLabelNow();
    }

    private long remainingMs() { //cuanto tiempo queda?
        return Math.max(0, countdownTotalMs - elapsedMs()); //5min - el tiempo transcurrido
    }

    private void updateTimeLabelNow() {//poner el tiempo en pantalla
        long displayMs = (timerMode == TimerMode.COUNT_UP) ? elapsedMs() : remainingMs();
        long sec = displayMs / 1000;
        txtTime.setText(String.format(Locale.getDefault(), "%02d:%02d", sec / 60, sec % 60));
    }
//llama todo el tiempo al tiempoajk
    private final Runnable timerRunnable = new Runnable() {
        @Override public void run() {

            //si está el overlay de tiempo pausa timer
            if (isTimeModeOverlayVisible()) {
                timerHandler.postDelayed(this, 250);
                return;
            }

            //si hay overlay de win/over pausa timer
            if (isOverlayVisible()) {
                timerHandler.postDelayed(this, 250);
                return;
            }

            updateTimeLabelNow();//acutaliza el string tiempo

            //en la cuenta atras, si llega a 0, se acaba el tiempo
            if (timerMode == TimerMode.COUNTDOWN && remainingMs() <= 0) {
                showOverlay("GAME OVER", "Se acabó el tiempo", false);
                return;
            }

            timerHandler.postDelayed(this, 1000);//se vuelve a ejectuar cada segundo
        }
    };

    private void resetGame() {
        hideOverlay();//oculta overlaygamelose
        winShown = false;
        undoStack.clear();

        //limpiar tablero
        for (int r = 0; r < N; r++)
            for (int c = 0; c < N; c++)
                tablero[r][c] = 0;

        score = 0;
        moves = 0;

        // limpiar fichas
        clearFichasUI();

        //añado 2 fichas
        spawnFicha(true);
        spawnFicha(true);

        saveBestIfNeeded();
        updateHud();//setea los valores,score,best,mov

        btnUndoUses = 0;
        updateBtnUndoState();

        startTimerFresh();
    }

    private void undo() {
        if (undoStack.isEmpty()) return; //si no hay nada guaradado sale

        GameState state = undoStack.pop();//sacar el ultimo estado guardado

        hideOverlay();//ocultaoverridewinlose

        // restaurar lógica al que guardamos
        tablero = copyBoard(state.tablero);
        score = state.score;
        moves = state.moves;
        winShown = state.winShown;

        timerMode = state.timerMode;
        countdownTotalMs = state.countdownTotalMs;

        clearFichasUI();//se borra todo
        rebuildFichasUI();//se reconstruye

        saveBestIfNeeded();//guardar mejor puntuacion
        updateHud();//se actualiza el estado todo

        setElapsedMs(state.elapsedMs);//restarua tiempo con el que se guardo
    }

    private void updateHud() {
        txtScore.setText(String.valueOf(score));
        txtBest.setText(String.valueOf(best));
        txtMoves.setText(String.valueOf(moves));
    }

    private void saveBestIfNeeded() {// guarda la mejor puntuaciib
        if (score > best) {
            best = score;
            prefs.edit().putInt("best_score", best).apply();
        }
    }


    private void animateFichaMove(Ficha ficha, int newRow, int newCol, Runnable onEnd) {
        if (ficha == null || ficha.view == null) {
            if (onEnd != null) onEnd.run();
            return; //si no hay ficha no hay vista = no hay animacion
        }
        //Si pasa de columna 1 a 3, se mueve 2 celdas → 2 × (tamañoCelda + separación)
        float targetX = (newCol - ficha.col) * (cellSizePx + gapPx);
        float targetY = (newRow - ficha.row) * (cellSizePx + gapPx);
        //translation para animar
        ficha.view.animate()
                .translationX(targetX)
                .translationY(targetY)
                .setDuration(120)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> {
                    // actualizar posición interna
                    ficha.row = newRow;
                    ficha.col = newCol;

                    // reset de translation
                    ficha.view.setTranslationX(0f);
                    ficha.view.setTranslationY(0f);

                    // fijar posición final con margins
                    FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) ficha.view.getLayoutParams();
                    lp.leftMargin = newCol * (cellSizePx + gapPx);
                    lp.topMargin  = newRow * (cellSizePx + gapPx);
                    ficha.view.setLayoutParams(lp);

                    if (onEnd != null) onEnd.run();
                })
                .start();
    }

    //moverse filas
    private int lineToRow(int lineIndex, int linePos, Direction dir) {
        if (dir == Direction.LEFT || dir == Direction.RIGHT) return lineIndex;
        return (dir == Direction.UP) ? linePos : (N - 1 - linePos);
    }

    //moverse col
    private int lineToCol(int lineIndex, int linePos, Direction dir) {
        if (dir == Direction.UP || dir == Direction.DOWN) return lineIndex;
        //si estas en la columna 2, por ejemplo, y a pos es 0, y fila es 3, es poirque se va hacia abajo
        return (dir == Direction.LEFT) ? linePos : (N - 1 - linePos);
    }

    //devuelve una lista con los numero actuales, sin los 0, para luego comprobar la posible suma
    private List<FichaRef> extractFichasInLine(int lineIndex, Direction dir) {
        List<FichaRef> refs = new ArrayList<>();
        for (int i = 0; i < N; i++) {
            int r = lineToRow(lineIndex, i, dir);
            int c = lineToCol(lineIndex, i, dir);

            if (tablero[r][c] != 0 && fichasUI[r][c] != null) {
                refs.add(new FichaRef(fichasUI[r][c], tablero[r][c], i));
            }
        }
        return refs;
    }

    //construye el plan del movimiento, no lo modifica aun, calcula
    private PlanMovimiento buildMovePlan(Direction dir) {
        int[][] nuevoTablero = new int[N][N];
        List<AnimMovimiento> animaciones = new ArrayList<>();
        int scoreGain = 0;
        boolean moved = false;

        for (int line = 0; line < N; line++) {
            List<FichaRef> refs = extractFichasInLine(line, dir);

            int writePos = 0;
            int idx = 0;

            while (idx < refs.size()) {//avanza por la lista de fichas mientras haya
                FichaRef a = refs.get(idx);

                //fusion si hay siguiente con mismo valor
                if (idx + 1 < refs.size() && refs.get(idx + 1).value == a.value) {
                    FichaRef b = refs.get(idx + 1);

                    int targetRow = lineToRow(line, writePos, dir);//escribir nueva ficha
                    int targetCol = lineToCol(line, writePos, dir);

                    int mergedValue = a.value * 2;
                    scoreGain += mergedValue;

                    // a sigue vivo
                    animaciones.add(new AnimMovimiento(a.ficha, a.ficha.row, a.ficha.col, targetRow, targetCol,
                            true, true, mergedValue));
                    // b se elimina
                    animaciones.add(new AnimMovimiento(b.ficha, b.ficha.row, b.ficha.col, targetRow, targetCol,
                            true, false, mergedValue));

                    nuevoTablero[targetRow][targetCol] = mergedValue;

                    moved = true;
                    writePos++;
                    idx += 2;
                } else {
                    int targetRow = lineToRow(line, writePos, dir); //se coloca en la siguiente posicion vacia
                    int targetCol = lineToCol(line, writePos, dir);

                    animaciones.add(new AnimMovimiento(a.ficha, a.ficha.row, a.ficha.col, targetRow, targetCol,
                            false, true, a.value));

                    nuevoTablero[targetRow][targetCol] = a.value;

                    if (a.ficha.row != targetRow || a.ficha.col != targetCol) moved = true;

                    writePos++;
                    idx += 1;
                }
            }
        }

        return new PlanMovimiento(nuevoTablero, animaciones, scoreGain, moved);
    }

    //pop cuando hay fusion
    private void applyMergeVisuals(List<AnimMovimiento> merges) {
        for (AnimMovimiento a : merges) {//recorremos animaciones con fusion
            if (!a.merged) continue;

            if (!a.survivor) {
                if (a.ficha != null && a.ficha.view != null) {
                    tileLayer.removeView(a.ficha.view);
                }
            } else {
                Ficha f = a.ficha;
                f.value = a.newValue;
                f.view.setText(String.valueOf(a.newValue));
                applyTileStyle(f.view, a.newValue);
                popMerge(f.view);
            }
        }
    }

//ordena primero animaciones y luego cambios fiunales
    private void runMoveAnimations(PlanMovimiento plan, Runnable onAllEnd) {
        int pendingMoves = 0;
        List<AnimMovimiento> merges = new ArrayList<>();

        for (AnimMovimiento a : plan.animaciones) {
            if (a.merged) merges.add(a);
            if (a.reallyMoves()) pendingMoves++;//contar cuantas fichas se mueven
        }

        if (pendingMoves == 0) {
            applyMergeVisuals(merges);
            if (onAllEnd != null) onAllEnd.run();
            return;
        }

        final int[] left = { pendingMoves }; //para saber cuantas animaciones faltan por temrinar

        for (AnimMovimiento a : plan.animaciones) {
            if (a.reallyMoves()) {//si se mueve la fixhca la animamos
                animateFichaMove(a.ficha, a.toRow, a.toCol, () -> {
                    left[0]--;//retrocedemos si es 0, ya acabaron todas.
                    if (left[0] == 0) {
                        applyMergeVisuals(merges);
                        if (onAllEnd != null) onAllEnd.run();
                    }
                });
            } else {
                //actualizar pos actual, para la coherencia
                a.ficha.row = a.toRow;
                a.ficha.col = a.toCol;
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (isTimeModeOverlayVisible()) return true; //bloquea la pantalla si hay overlay
        if (isOverlayVisible()) return true;
        return gestureDetector.onTouchEvent(e) || super.onTouchEvent(e);
    }

    private class GestureListener extends GestureDetector.SimpleOnGestureListener {
        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
            float dx = e2.getX() - e1.getX();// si es + derecha, - iz / dy + abajo, - arriba
            float dy = e2.getY() - e1.getY();

            if (Math.abs(dx) > Math.abs(dy)) {
                if (dx > 0) move(Direction.RIGHT);
                else move(Direction.LEFT);
            } else {
                if (dy > 0) move(Direction.DOWN);
                else move(Direction.UP);
            }
            return true;
        }
    }
    //esto es lo que CONECTA TODO
    private void move(Direction dir) {
        if (isTimeModeOverlayVisible()) return;
        if (isOverlayVisible()) return; //comprovación de overlays

        if (timerMode == TimerMode.COUNTDOWN && remainingMs() <= 0) {
            showOverlay("GAME OVER", "Se acabó el tiempo", false);
            return;
        }//comprobar si el tiempo se acabo

        PlanMovimiento plan = buildMovePlan(dir);
        if (!plan.moved) return;

        saveState();//para el retroceso.
        score += plan.scoreGain;//sumar puntos ganados

        runMoveAnimations(plan, () -> { //animar fichas
            // aplicar tablero
            tablero = plan.nuevoTablero;

            // reset UI refs
            for (int r = 0; r < N; r++)
                for (int c = 0; c < N; c++)
                    fichasUI[r][c] = null;

            // reubicar los vivos
            for (AnimMovimiento a : plan.animaciones) {
                if (!a.survivor) continue;
                Ficha f = a.ficha;
                fichasUI[f.row][f.col] = f;
            }

            // spawn nueva ficha
            spawnFicha(true);

            moves++;
            saveBestIfNeeded();
            updateHud();//guardar valores, score,mov

            if (!winShown && has2048()) {
                winShown = true;
                showOverlay("YOU WIN", "Llegaste a 2048", true);
            }

            if (!hasMovesAvailable()) {
                showOverlay("GAME OVER", "No quedan movimientos", false);
            }
        });
    }

    private void saveState() {
        undoStack.push(new GameState(
                copyBoard(tablero),
                score,
                moves,
                elapsedMs(),
                winShown,
                timerMode,
                countdownTotalMs
        ));
        if (undoStack.size() > 20) undoStack.removeLast();
    }

    private void clearFichasUI() {
        tileLayer.removeAllViews();
        for (int r = 0; r < N; r++)
            for (int c = 0; c < N; c++)
                fichasUI[r][c] = null;
    }

    private void rebuildFichasUI() {//vuelve a crear talbero para el udndo
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                if (tablero[r][c] != 0) {
                    createFicha(tablero[r][c], r, c, false);
                }
            }
        }
    }

    private void spawnFicha(boolean anim) {
        List<int[]> emptyCells = new ArrayList<>();
        for (int r = 0; r < N; r++)
            for (int c = 0; c < N; c++)
                if (tablero[r][c] == 0)
                    emptyCells.add(new int[]{r, c}); //recorre para buscar celdas vacías

        if (emptyCells.isEmpty()) return;//si no hay huecos no hace nada

        int[] pos = emptyCells.get(random.nextInt(emptyCells.size()));//elige celda vacía la azar
        int value = (random.nextInt(10) == 0) ? 4 : 2; //decide el valor entre 4 y 2.

        tablero[pos[0]][pos[1]] = value; //actualiza el tablero
        createFicha(value, pos[0], pos[1], anim); //añade la ficha
    }

    private void createFicha(int value, int row, int col, boolean anim) {
        TextView tv = new TextView(this);
        tv.setText(String.valueOf(value));
        tv.setGravity(android.view.Gravity.CENTER);
        tv.setTypeface(Typeface.DEFAULT_BOLD);//en negrita

        applyTileStyle(tv, value);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(cellSizePx, cellSizePx); //calcula la posicion
        lp.leftMargin = col * (cellSizePx + gapPx);
        lp.topMargin  = row * (cellSizePx + gapPx);

        tileLayer.addView(tv, lp);
        fichasUI[row][col] = new Ficha(value, row, col, tv);

        if (anim) popIn(tv);
    }
    private void applyTileStyle(TextView tv, int value) {
        int bg;
        int text;

        switch (value) {
            case 2:    bg = getColor(R.color.tile_2);    text = getColor(R.color.tile_text_dark);  break;
            case 4:    bg = getColor(R.color.tile_4);    text = getColor(R.color.tile_text_dark);  break;
            case 8:    bg = getColor(R.color.tile_8);    text = getColor(R.color.tile_text_light); break;
            case 16:   bg = getColor(R.color.tile_16);   text = getColor(R.color.tile_text_light); break;
            case 32:   bg = getColor(R.color.tile_32);   text = getColor(R.color.tile_text_light); break;
            case 64:   bg = getColor(R.color.tile_64);   text = getColor(R.color.tile_text_light); break;
            case 128:  bg = getColor(R.color.tile_128);  text = getColor(R.color.tile_text_light); break;
            case 256:  bg = getColor(R.color.tile_256);  text = getColor(R.color.tile_text_light); break;
            case 512:  bg = getColor(R.color.tile_512);  text = getColor(R.color.tile_text_light); break;
            case 1024: bg = getColor(R.color.tile_1024); text = getColor(R.color.tile_text_light); break;
            case 2048: bg = getColor(R.color.tile_2048); text = getColor(R.color.tile_text_light); break;
            default:   bg = getColor(R.color.rosaorcuro);text = getColor(R.color.white);           break;
        }

        tv.setBackground(makeRounded(bg));
        tv.setTextColor(text);

        if (value < 128) tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        else if (value < 1024) tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        else tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
    }

    private void popIn(View v) {
        v.setScaleX(0.6f);
        v.setScaleY(0.6f);
        v.setAlpha(0f);
        v.animate()
                .alpha(1f)
                .scaleX(1f).scaleY(1f)
                .setDuration(140)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    private void popMerge(View v) {
        v.animate()
                .scaleX(1.14f).scaleY(1.14f)
                .setDuration(90)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> v.animate()
                        .scaleX(1f).scaleY(1f)
                        .setDuration(90)
                        .setInterpolator(new AccelerateDecelerateInterpolator())
                        .start())
                .start();
    }
//helpers
    private int[][] copyBoard(int[][] b) {//copia del tableto
        int[][] out = new int[N][N];
        for (int r = 0; r < N; r++)
            System.arraycopy(b[r], 0, out[r], 0, N);
        return out;
    }

    private int dp(int v) {//convierte dp en px, para otras pantallas
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private android.graphics.drawable.GradientDrawable makeRounded(int color) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(12));
        return d;//color de fondo y bordes redondeados
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timerHandler.removeCallbacks(timerRunnable);
    }
}