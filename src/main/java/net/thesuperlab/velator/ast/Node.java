package net.thesuperlab.velator.ast;

import java.util.List;

public record Node(String token, List<Node> children) {
}
