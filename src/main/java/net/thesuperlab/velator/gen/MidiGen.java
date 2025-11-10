package net.thesuperlab.velator.gen;

import javax.sound.midi.*;
import java.io.File;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MidiGen {
	public static final Map<String, Integer> NOTE_OFFSETS = Map.ofEntries(
			new AbstractMap.SimpleEntry<>("C", 0),
			new AbstractMap.SimpleEntry<>("C#", 1),
			new AbstractMap.SimpleEntry<>("Db", 1),
			new AbstractMap.SimpleEntry<>("D", 2),
			new AbstractMap.SimpleEntry<>("D#", 3),
			new AbstractMap.SimpleEntry<>("Eb", 3),
			new AbstractMap.SimpleEntry<>("E", 4),
			new AbstractMap.SimpleEntry<>("F", 5),
			new AbstractMap.SimpleEntry<>("F#", 6),
			new AbstractMap.SimpleEntry<>("Gb", 6),
			new AbstractMap.SimpleEntry<>("G", 7),
			new AbstractMap.SimpleEntry<>("G#", 8),
			new AbstractMap.SimpleEntry<>("Ab", 8),
			new AbstractMap.SimpleEntry<>("A", 9),
			new AbstractMap.SimpleEntry<>("A#", 10),
			new AbstractMap.SimpleEntry<>("Bb", 10),
			new AbstractMap.SimpleEntry<>("B", 11)
	);

	public static int noteToMidi(String noteName, int octave) {
		if(!NOTE_OFFSETS.containsKey(noteName)) {
			throw new IllegalArgumentException("Invalid note name: " + noteName);
		}

		// (octave + 1) * 12 + note offset
		return (octave + 1) * 12 + NOTE_OFFSETS.get(noteName);
	}

	public static int parseLineToMidi(String line) {
		Pattern pattern = Pattern.compile("([A-G][b#]?)\\s*(\\d+)");
		Matcher matcher = pattern.matcher(line);

		if(matcher.find()) {
			String noteName = matcher.group(1);
			int octave = Integer.parseInt(matcher.group(2));
			return noteToMidi(noteName, octave);
		}

		return -1; // No note found
	}

	public static void exportMidi(String vPortString, String filename) {
		List<Integer> midiNotes = new ArrayList<>();
		for(String line : vPortString.lines().toList()) {
			int midiNote = parseLineToMidi(line);
			if(midiNote != -1) {
				midiNotes.add(midiNote);
				System.out.println(line.trim() + " -> MIDI: " + midiNote);
			}
		}

		System.out.println("Saving MIDI file...");
		try {
			saveToMidiFile(midiNotes, filename);
		} catch(Exception e) {
			e.printStackTrace();
		}
	}

	public static void saveToMidiFile(List<Integer> midiNotes, String filename) throws Exception {
		Sequence sequence = new Sequence(Sequence.PPQ, 24);
		Track track = sequence.createTrack();

		int tick = 0;
		int velocity = 100;
		int noteDuration = 24;

		for(int midiNote : midiNotes) {
			// Note ON event
			ShortMessage noteOn = new ShortMessage();
			noteOn.setMessage(ShortMessage.NOTE_ON, 0, midiNote, velocity);
			track.add(new MidiEvent(noteOn, tick));

			// Note OFF event
			ShortMessage noteOff = new ShortMessage();
			noteOff.setMessage(ShortMessage.NOTE_OFF, 0, midiNote, 0);
			track.add(new MidiEvent(noteOff, tick + noteDuration));

			tick += noteDuration;
		}

		File file = new File(filename);
		if(file.exists()) file.delete();
		MidiSystem.write(sequence, 1, file);
		System.out.println("MIDI file saved to: " + filename);
	}
}