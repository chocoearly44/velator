package net.thesuperlab.velator.lexer;

import net.thesuperlab.velator.ast.Node;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class Lexer {
	public static Node ast(List<String> tokens) {
		Node root = new Node("root_node", new ArrayList<>());

		Stack<Node> stack = new Stack<>();
		stack.push(root);

		boolean rootMode = false; // very very very ugly hack
		LexerState state = LexerState.COMMAND;
		StringBuilder constBldr = new StringBuilder();

		for(String token : tokens) {
			switch(state) {
				case COMMAND -> {
					switch(token) {
						case "root" -> {
							Node typeNode = new Node(token, new ArrayList<>());
							stack.peek().children().add(typeNode);
							stack.push(typeNode);
							rootMode = true;
						}
						case "(" -> state = LexerState.CONSTANT;
						case "print" -> {
							Node commandNode = new Node(token, new ArrayList<>());
							stack.peek().children().add(commandNode);
							stack.push(commandNode);
						}
						case "{" -> state = LexerState.PARAMS;
						default -> {
							System.err.println("Unsupported or unrecognized command: " + token);
							return null;
						}
					}
				}
				case PARAMS -> {
					switch(token) {
						case "val", "expr" -> {
							Node paramNode = new Node(token, new ArrayList<>());
							stack.peek().children().add(paramNode);
							stack.push(paramNode);
						}
						case "{" -> state = LexerState.VALUE;
						case "}" -> {
							state = LexerState.COMMAND;
							stack.pop();
						}
						default -> {
							System.err.println("Unsupported or unrecognized parameter: " + token);
							return null;
						}
					}
				}
				case VALUE -> {
					switch(token) {
						case "int" -> {
							Node typeNode = new Node(token, new ArrayList<>());
							stack.peek().children().add(typeNode);
							stack.push(typeNode);
						}
						case "(" -> state = LexerState.CONSTANT;
						case "+", "-", "*", "/", "%" -> {
							Node opNode = new Node(token, new ArrayList<>());
							stack.peek().children().add(opNode);
						}
						case "}" -> {
							stack.pop();
							state = LexerState.PARAMS;
						}
						default -> {
							System.err.println("Unsupported or unrecognized value/expression: " + token);
							return null;
						}
					}
				}
				case CONSTANT -> {
					if(token.equals(")")) {
						Node constNode = stack.pop();
						constNode.children().add(new Node(constBldr.toString(), new ArrayList<>()));
						constBldr = new StringBuilder();

						if(rootMode) {
							state = LexerState.COMMAND;
							rootMode = false;
						} else {
							state = LexerState.VALUE;
						}
					} else {
						constBldr.append(token);
					}
				}
			}
		}

		return root;
	}

	enum LexerState {
		COMMAND,
		PARAMS,
		VALUE,
		CONSTANT
	}
}
