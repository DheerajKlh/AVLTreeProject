package newproject.klh.avl.model;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TreeJson {
	public String name; // The number inside the node
    public Map<String, String> attributes; // Extra info (like height)
    public List<TreeJson> children;
    public TreeJson(String name) {
    	this.name = name;
        this.children = new ArrayList<>();
        this.attributes = new HashMap<>();
    }
}
