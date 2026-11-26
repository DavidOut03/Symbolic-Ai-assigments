package adversarialsearch;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class Game {

	State b;
	int nodesVisited;

	public Game() {
		b=new State("data/board.txt");
		nodesVisited = 0;
	}

	public State getState() {
		return b;
	}

	public State minimax(State node, int agentId, int maxDepth, int depth) {
		nodesVisited++;
		if(node.isLeaf() || depth == maxDepth)
			return node;

		List<State> children = new ArrayList<>();
		for(String action : node.legalMoves(node.turn)) {
			State child = node.copy();
			child.execute(action);
			children.add(child);
		}

		State returned = null;
		boolean isAgentsTurn = node.turn == agentId;
		double bestValue = isAgentsTurn ? Double.NEGATIVE_INFINITY
				: Double.POSITIVE_INFINITY;

		for (State child : children) {
			State result = minimax(child, agentId, maxDepth, depth + 1);
			double resultValue = result.value(agentId);

			if(isAgentsTurn && resultValue > bestValue) {
				returned = result;
				bestValue = resultValue;
			}

			if(!isAgentsTurn && resultValue < bestValue) {
				returned = result;
				bestValue = resultValue;
			}

		}

		return returned == null ? node : returned;
	}

	public State alfaBeta(State node, int agentId, int maxDepth, int depth, double alfa, double beta) {
		nodesVisited++;
		if(node.isLeaf() || depth == maxDepth)
			return node;

		List<State> children = new ArrayList<>();
		for(String action : node.legalMoves(node.turn)) {
			State child = node.copy();
			child.execute(action);
			children.add(child);
		}

		State returned = null;

		boolean isAgentsTurn = node.turn == agentId;
		double bestValue = isAgentsTurn ? Double.NEGATIVE_INFINITY
				: Double.POSITIVE_INFINITY;


		for (State child : children) {
			State result = alfaBeta(child, agentId, maxDepth, depth + 1, alfa, beta);
			double resultValue = result.value(agentId);

			if(isAgentsTurn && resultValue > bestValue) {
				returned = result;
				bestValue = resultValue;
				alfa = Math.max(alfa, resultValue);
			}

			if(!isAgentsTurn && resultValue < bestValue) {
				returned = result;
				bestValue = resultValue;
				beta = Math.min(beta, resultValue);
			}

			if(beta <= alfa)
				break;

		}

		return returned == null ? node : returned;
	}

	public void test() {
		System.out.println();
		System.out.println("max-depth: 7");
		State x = b.copy();
		System.out.println(minimax(x, x.turn, 7, 0));
		System.out.println();
		State y = b.copy();
		System.out.println(minimax(y, y.turn, 13, 0));



		System.out.println();
		for (int i = 3; i <= 13; i++) {
			nodesVisited = 0;
			minimax(b, b.turn, i, 0);
			int minimaxNodes = nodesVisited;

			nodesVisited = 0;
			alfaBeta(b, b.turn, i, 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
			int alfaBetaNodes = nodesVisited;

			System.out.printf("Maxdepth: %s, nodes visited: minimax: %s alfa-beta: %s%n", i, minimaxNodes, alfaBetaNodes);
		}
		System.out.println();

		System.out.println(minimax(b, b.turn, 11, 0));

		while (!b.isLeaf()){
			System.out.println(b.toString());
			System.out.println("Legal moves for agent with turn:" + b.legalMoves());
			b.execute(b.legalMoves().get((int)(Math.random()*b.legalMoves().size())));
		}



	}
	
}
