import java.awt.Color;
import java.awt.event.KeyEvent;

import edu.princeton.cs.introcs.StdDraw;

public class Game {
	private double smallBallVelocity = 0.005;
	private double bigBallVelocity = 0.01;
	private int ballCount = 3;
	private double[] ballX;
	private double[] ballY;
	private double[] ballXVelocity;
	private double[] ballYVelocity;
	private double radius = 0.025;
	private int score = 0;
	private int highscore = 0;
	private double playerX = 0.5;
	private double playerY = 0.5;
	private double playerSpeed = 0.01;
	private long scoreTimer;
	private long ballAddTimer;

	public Game() {
		scoreTimer = System.currentTimeMillis();
		ballAddTimer = System.currentTimeMillis();
		initializeBalls();
	}

	public static void main(String[] args) {
		Game game = new Game();
		game.run();
	}

	private void initializeBalls() {
		ballX = new double[ballCount];
		ballY = new double[ballCount];
		ballXVelocity = new double[ballCount];
		ballYVelocity = new double[ballCount];
		
		for(int i = 0; i < ballCount; i++) {
			ballX[i] = Math.random();
			ballY[i] = Math.random();
			ballXVelocity[i] = Math.random() * (bigBallVelocity - smallBallVelocity) + smallBallVelocity;
			ballYVelocity[i] = Math.random() * (bigBallVelocity - smallBallVelocity) + smallBallVelocity;
		}
	}

	private void run() {
		StdDraw.enableDoubleBuffering();
		
		while (true) {
			StdDraw.clear();
			
			updateBalls();
			checkPlayerCollided();
			handlePlayerInput();
			constrainPlayerPosition();
			updateScore();
			addNewBall();
			
			render();
			
			StdDraw.show();
			StdDraw.pause(10);
		}
	}

	private void checkPlayerCollided() {
		boolean playerCollided = checkPlayerCollisions();
		
		if(playerCollided) {
			resetGame();
		}
	}

	private void updateBalls() {
		for(int i = 0; i < ballCount; i++) {
			ballX[i] = ballX[i] + ballXVelocity[i];
			ballY[i] = ballY[i] + ballYVelocity[i];
			
			if(ballX[i] + radius > 1 || ballX[i] - radius < 0) { 
				ballXVelocity[i] = -ballXVelocity[i];
			}
			if(ballY[i] + radius > 1 || ballY[i] - radius < 0) { 
				ballYVelocity[i] = -ballYVelocity[i];
			}
			
			for(int j = 0; j < ballCount; j++) {
				if(i != j) {
					double distance = Math.sqrt(Math.pow(ballX[i] - ballX[j], 2) + Math.pow(ballY[i] - ballY[j], 2));
					if(distance < 2 * radius) {
						ballXVelocity[i] = -ballXVelocity[i];
						ballYVelocity[i] = -ballYVelocity[i];
					}
				}
			}
		}
	}

	private boolean checkPlayerCollisions() {
		for(int i = 0; i < ballCount; i++) {
			double distance = Math.sqrt(Math.pow(ballX[i] - playerX, 2) + Math.pow(ballY[i] - playerY, 2));
			if(distance < 2 * radius) {
				return true;
			}
		}
		return false;
	}

	private void resetGame() {
		ballCount = 3;
		initializeBalls();
		score = 0;
		scoreTimer = System.currentTimeMillis();
		ballAddTimer = System.currentTimeMillis();
		playerX = 0.5;
		playerY = 0.5;
	}

	private void handlePlayerInput() {
		if(StdDraw.isKeyPressed(KeyEvent.VK_W)) {
			playerY = playerY + playerSpeed;
		}
		if(StdDraw.isKeyPressed(KeyEvent.VK_S)) {
			playerY = playerY - playerSpeed;
		}
		if(StdDraw.isKeyPressed(KeyEvent.VK_A)) {
			playerX = playerX - playerSpeed;
		}
		if(StdDraw.isKeyPressed(KeyEvent.VK_D)) {
			playerX = playerX + playerSpeed;
		}
	}

	private void constrainPlayerPosition() {
		if(playerX > 1) {
			playerX = 1;
		}
		if(playerX < 0) {
			playerX = 0;
		}
		if(playerY > 1) {
			playerY = 1;
		}
		if(playerY < 0) {
			playerY = 0;
		}
	}

	private void updateScore() {
		long currentTime = System.currentTimeMillis();
		if(currentTime > scoreTimer + 1000) {
			score++;
			if(score > highscore) {
				highscore = score;
			}
			scoreTimer = currentTime;
		}
	}

	private void addNewBall() {
		long currentTime = System.currentTimeMillis();
		if(currentTime > ballAddTimer + 10000) {
			ballCount++;
			double[] newBallX = new double[ballCount];
			double[] newBallY = new double[ballCount];
			double[] newBallXVelocity = new double[ballCount];
			double[] newBallYVelocity = new double[ballCount];
			
			for(int i = 0; i < ballCount - 1; i++) {
				newBallX[i] = ballX[i];
				newBallY[i] = ballY[i];
				newBallXVelocity[i] = ballXVelocity[i];
				newBallYVelocity[i] = ballYVelocity[i];
			}
			
			newBallX[ballCount-1] = Math.random();
			newBallY[ballCount-1] = Math.random();
			newBallXVelocity[ballCount-1] = Math.random() * (bigBallVelocity - smallBallVelocity) + smallBallVelocity;
			newBallYVelocity[ballCount-1] = Math.random() * (bigBallVelocity - smallBallVelocity) + smallBallVelocity;
			
			ballX = newBallX;
			ballY = newBallY;
			ballXVelocity = newBallXVelocity;
			ballYVelocity = newBallYVelocity;
			ballAddTimer = currentTime;
		}
	}

	private void render() {
		StdDraw.setPenColor(Color.red);
		for(int i = 0; i < ballCount; i++) {
			StdDraw.filledCircle(ballX[i], ballY[i], radius);
		}
		
		StdDraw.setPenColor(Color.black);
		StdDraw.filledCircle(playerX, playerY, radius);
		StdDraw.text(0.5, 0.1, "Score: " + score + " High Score: " + highscore);
	}
}
