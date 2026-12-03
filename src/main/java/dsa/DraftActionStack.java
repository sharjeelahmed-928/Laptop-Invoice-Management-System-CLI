package dsa;

import java.util.Stack;

// Stack example: last saved draft action can be undone first.
public class DraftActionStack {
    private Stack<String> actions = new Stack<>();

    public void add(String action) {
        actions.push(action);
    }

    public String undo() {
        if (actions.empty()) {
            return "Nothing to undo.";
        }
        return actions.pop();
    }
}
