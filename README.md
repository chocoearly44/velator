# Velator

## What is it and what it isn't?

Velator is a compiler for an abstract language for Velato called VAssembly. It's sort of like Assembly, if Assembly
decided music notation was the superior format and MIDI files were the future of programming, and was nothing like any
assembly you've ever seen. Picture a language that exists purely to stop you from manually calculating which C# note
maps to a stack push operation at 2 AM. It's not a programming language in its own right - it's more like Velato's
extremely practical friend who translates your semi human-readable code into a *genius* musical piece (and somehow makes
it work).

### Still not sure what it is?

Basically, your VAssembly programs first get transpiled to VPort language and then to MIDI files that are valid Velato
programs. Why MIDI? Because Velato decided that was the hill it wanted to die on. But why not just write MIDI files
directly? Simple - You're not a masochist.

### So, why even make it?

Because manually composing programs as MIDI files is absolutely deranged. Also, Velato is an esoteric language where the
pitch and order of notes determine commands, and if you think I'm going to remember which interval represents a
conditional jump without a translator, you're out of your mind. This exists so you can actually program in Velato
without questioning every life decision that led you there.

### Is it production ready?

No! Are you insane? I barely tested this code myself. This is a project made by someone who thought "you know what's
missing from my life? Manually debugging MIDI file generation." If you're looking for enterprise-grade, battle-tested
software, you've taken a very wrong turn. This is hobby-grade chaos at best.

Use it for fun, use it for learning, use it to confuse your friends - but for the love of all that is holy, don't use it
for anything important. I take no responsibility for any musical abominations or runtime disasters that occur.

You have been warned.

## Features

- Human-readable-ish syntax (because reading MIDI files isn't)
- Simplified representation of musical programming concepts (so you don't need a music degree)
- Java-based implementation (because apparently I enjoy pain)

## Getting Started

1. Create your very own VAssembly file
2. Add code

```vasm
root(E4)

print {
	val {
		int(6)
	}
}

print {
	expr {
		int(9) + int(10)
	}
}
```

3. Compile it
4. Run it
5. Enjoy your music

### Supported operations

As you can see I wasn't bothered implementing every Velato operation, but here's a list of the ones I've implemented:

1. You can set the root note (please put that as a first operation)
2. You can print literals (you have to use `val` instruction)
3. You can also print math expression (you have to use `expr` instruction)
    - A note, can use multiple math operations, such as `+`, `-`, `*`, `/` and `%`
4. That's pretty much it ig

### A word about VPort

VPort is an intermediary language (much like java bytecode) that is directly translated into MIDI notes. It is very
similar to original VAssembly code, but it is a very much almost a 1:1 representation of a final Velato program.

It will ignore whitespaces and will just read notes (e.g. `Ab1`, `C#2`, ...) that are on the start of the lines. You can
also comment every line with ` | comment`. Velator compiler will also comment every line by default.

*Example VPort code of above program:*

```vport
E4 | root note
E4 | end expression

Db5 | special command
	B4| print
		Ab4 | value
			B4 | int
				C5 | 6
			B4 | end constant
E4 | end expression

Db5 | special command
	B4| print
		Ab4 | value
			B4 | int
				Eb5 | 9
			B4 | end constant
		B4 | math operation
			B4 | simple math operation
				Ab4 | +
		Ab4 | value
			B4 | int
				E5 | 10
			B4 | end constant
E4 | end expression
```

## Contributing

If you are crazy enough to want to contribute to this project, feel free to do so. I'm not sure who would willingly work
this codebase, but to each their own.

## Development

- Java Development Kit (JDK)
- Maven (for building the project)
- A questionable appreciation for esoteric languages
- Spare sanity (invest only what you can afford to lose)

### Building the Project

```bash
mvn clean package
```