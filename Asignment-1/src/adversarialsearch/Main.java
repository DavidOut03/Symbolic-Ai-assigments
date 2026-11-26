package adversarialsearch;


/**
 * Project
 * Two agents competing in a maze for food
 *
 * Win condition:
 * 1. The other agent has no legal moves
 * 2. The agent has more food
 *
 * End condition: when all food has been collected or when one of the agent has no legal move left
 *
 * Allowed moves when no wall: up, right, down, left, eat and block.
 * up, right, down, left = one step in that direction
 * Eat is at the current position if there is a patch
 * Block drops a wall at that location making it imposible to move to that location and is only legal if agent is on an empty spot, no food or wall
 *
 * Fixed position in maze each turn select action agents can occupy the same location
 */

public class Main {

	static void main() {
		Game g = new Game();
		System.out.println(g.getState());
		g.test();
	}



}


