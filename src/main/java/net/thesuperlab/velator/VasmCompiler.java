package net.thesuperlab.velator;

import net.thesuperlab.velator.ast.Node;
import net.thesuperlab.velator.gen.CodeGen;
import net.thesuperlab.velator.gen.MidiGen;
import net.thesuperlab.velator.lexer.Lexer;
import net.thesuperlab.velator.tokenizer.Tokenizer;

import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class VasmCompiler {
	public static void main(String[] args) throws Exception {
		boolean vPortSource = false;

		if(args.length < 2) {
			System.err.println("Usage: java -jar vasm-compiler.jar <input file> <output file> <output vport source [true/false]>");
			System.exit(1);
		}

		if(args.length == 3) {
			vPortSource = args[2].equals("true");
		}

		List<String> tokens = Tokenizer.tokenize(new FileInputStream(args[0]));
		System.out.println("Tokens:");
		System.out.println(tokens);
		System.out.println("=======================\n");

		Node root = Lexer.ast(tokens);
		System.out.println("AST:");
		debugTraverse(root, 0);
		System.out.println("=======================\n");

		System.out.println("Generated VPORT code:");
		StringBuilder sb = new CodeGen().generate(root, -1);
		String vPort = sb.toString().trim();

		if(vPortSource) {
			System.out.println("Exporting to VPORT source file...");
			Files.write(Path.of("export.vport"), sb.toString().getBytes(StandardCharsets.UTF_8));
			System.out.println("VPORT source file exported to export.vport");
		}

		System.out.println(vPort);
		System.out.println("=======================\n");

		System.out.println("MIDI map:");
		MidiGen.exportMidi(vPort, args[1]);
	}

	private static void debugTraverse(Node node, int depth) {
		if(node == null) return;

		for(int i = 0; i < depth; i++) {
			System.out.print("  ");
		}

		System.out.println(node.token());

		for(Node child : node.children()) {
			debugTraverse(child, depth + 1);
		}
	}
}
