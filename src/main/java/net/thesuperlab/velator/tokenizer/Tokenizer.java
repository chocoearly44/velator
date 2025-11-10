package net.thesuperlab.velator.tokenizer;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Tokenizer {
	public static List<String> tokenize(FileInputStream fis) {
		List<String> ret = new ArrayList<>();
		try(BufferedInputStream bis = new BufferedInputStream(fis)) {
			StringBuilder sb = new StringBuilder();
			int c1;
			while((c1 = bis.read()) != -1) {
				char c = (char) c1;
				if(c == ' ' || c == '\n' || c == '\r' || c == '\t') {
					continue;
				}

				if(c == '{' || c == '}' || c == '(' || c == ')'
						|| c == '+'|| c == '-'|| c == '*'|| c == '/' || c == '%') {
					if(!sb.isEmpty()) {
						ret.add(sb.toString());
					}

					ret.add(String.valueOf(c));
					sb = new StringBuilder();
				} else {
					sb.append(c);
				}
			}
		} catch(IOException e) {
			e.printStackTrace();
		}

		return ret;
	}
}
