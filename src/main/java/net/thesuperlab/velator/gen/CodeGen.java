package net.thesuperlab.velator.gen;

import net.thesuperlab.velator.ast.Node;

import java.util.AbstractMap;
import java.util.Map;

public class CodeGen {
	/**
	 * Semitones:
	 * <img src="https://uploads-cdn.omnicalculator.com/images/m-intervals.jpg">
	 */
	private static final Map<Integer, String> NOTES = Map.ofEntries(
			new AbstractMap.SimpleEntry<>(0, "C"),
			new AbstractMap.SimpleEntry<>(1, "Db"),
			new AbstractMap.SimpleEntry<>(2, "D"),
			new AbstractMap.SimpleEntry<>(3, "Eb"),
			new AbstractMap.SimpleEntry<>(4, "E"),
			new AbstractMap.SimpleEntry<>(5, "F"),
			new AbstractMap.SimpleEntry<>(6, "Gb"),
			new AbstractMap.SimpleEntry<>(7, "G"),
			new AbstractMap.SimpleEntry<>(8, "Ab"),
			new AbstractMap.SimpleEntry<>(9, "A"),
			new AbstractMap.SimpleEntry<>(10, "Bb"),
			new AbstractMap.SimpleEntry<>(11, "B")
	);

	private static final Map<Integer, Integer> DIGIT_OFFSET = Map.ofEntries(
			new AbstractMap.SimpleEntry<>(0, 1),
			new AbstractMap.SimpleEntry<>(1, 2),
			new AbstractMap.SimpleEntry<>(2, 3),
			new AbstractMap.SimpleEntry<>(3, 4),
			new AbstractMap.SimpleEntry<>(4, 5),
			new AbstractMap.SimpleEntry<>(5, 6),
			new AbstractMap.SimpleEntry<>(6, 8),
			new AbstractMap.SimpleEntry<>(7, 9),
			new AbstractMap.SimpleEntry<>(8, 10),
			new AbstractMap.SimpleEntry<>(9, 11)
	);

	private int rootNote = 0;
	private int rootOctave = 0;

	public StringBuilder generate(Node node, int depth) {
		StringBuilder sb = new StringBuilder();
		if(node == null) return sb;

		switch(node.token()) {
			case "root_node" -> {
				for(Node child : node.children()) {
					sb.append(generate(child, depth + 1));
					sb.append(relativeNote(0));
					sb.append(" | end expression\n\n");
				}
			}
			case "root" -> {
				sb.append(node.children().getFirst().token()).append(" | root note\n");

				String input = node.children().getFirst().token();
				int i = input.length() - 1;
				while(i >= 0 && Character.isDigit(input.charAt(i))) {
					i--;
				}

				String textPart = input.substring(0, i + 1);
				rootNote = MidiGen.NOTE_OFFSETS.get(textPart);

				String numberPart = input.substring(i + 1);
				int num = 0;
				if(!numberPart.isEmpty()) {
					num = Integer.parseInt(numberPart);
				}

				rootOctave = num;
			}
			case "print" -> {
				// Special command (major 6th = 9 st)
				sb.append("\t".repeat(depth));
				sb.append(relativeNote(9));
				sb.append(" | special command\n");
				depth++;

				sb.append("\t".repeat(depth));
				sb.append(relativeNote(7)); // perfect 5th = 7 st
				sb.append("| print\n");

				sb.append(generate(node.children().getFirst(), depth + 1));
			}
			case "val" -> sb.append(generate(node.children().getFirst(), depth));
			case "expr" -> {
				for(Node child : node.children()) {
					sb.append(generate(child, depth));
				}
			}
			case "int" -> {
				// Open value expression (3rd = ~4 st)
				sb.append("\t".repeat(depth));
				sb.append(relativeNote(4));
				sb.append(" | value\n");
				depth++;

				// Parse actual number
				String numberToken = node.children().getFirst().token();
				int val = Integer.parseInt(numberToken);
				boolean negative = val < 0;

				// positive int type (perfect 5th = 7 st)
				// negative int type (major 3rd = 4 st)
				sb.append("\t".repeat(depth));
				sb.append(relativeNote(negative ? 4 : 7));
				sb.append(" | ").append(negative ? "negative " : "positive ").append("int\n");

				String actualNumber = numberToken.replace("-", "");
				for(int i = 0; i < actualNumber.length(); i++) {
					char digit = actualNumber.charAt(i);

					depth++;
					sb.append("\t".repeat(depth));
					sb.append(relativeNote(DIGIT_OFFSET.get(digit - '0')));
					sb.append(" | ").append(digit).append("\n");
					depth--;
				}

				// Close constant (perfect 5th = 7 st)
				sb.append("\t".repeat(depth));
				sb.append(relativeNote(7));
				sb.append(" | end constant\n");
			}
			case "+", "-", "*", "/", "%" -> {
				// Math operation (5th = ~7 st)
				sb.append("\t".repeat(depth));
				sb.append(relativeNote(7));
				sb.append(" | math operation\n");
				depth++;

				// Every is a simple operation ()
				sb.append("\t".repeat(depth));
				sb.append(relativeNote(7));
				sb.append(" | simple math operation\n");
				depth++;

				sb.append("\t".repeat(depth));
				sb.append(relativeNote(
						switch(node.token()) {
							case "-" -> 2; // major 2nd = 2
							case "+" -> 4; // major 3rd = 4
							case "/" -> 5; // perfect 4th = 5
							case "*" -> 7; // perfect 5th = 7
							case "%" -> 8; // major 6th = 8
							default -> throw new IllegalStateException("Unexpected value: " + node.token());
						}
				));
				sb.append(" | ").append(node.token()).append("\n");
			}
		}

		return sb;
	}

	/**
	 * Get relative note to the root note
	 *
	 * @param offset Offset in semitones
	 */
	private String relativeNote(int offset) {
		int total = rootNote + offset;
		int noteIndex = Math.floorMod(total, 12); // wrap around every 12
		int octaveShift = total / 12; // count how many octaves higher
		int octave = rootOctave + octaveShift;

		return NOTES.get(noteIndex) + octave;
	}
}