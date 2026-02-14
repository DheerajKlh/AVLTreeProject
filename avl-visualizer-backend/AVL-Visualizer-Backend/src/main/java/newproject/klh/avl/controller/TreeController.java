package newproject.klh.avl.controller;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import newproject.klh.avl.service.AVLTreeService;

@RestController
@RequestMapping("/api/avl")
@CrossOrigin(origins = "http://localhost:3000")
public class TreeController {

    @Autowired
    private AVLTreeService avlService;

    @GetMapping
    public Object getTree() {
        return avlService.getTree();
    }

    // CHANGED TO @GetMapping FOR EASY BROWSER TESTING
    @GetMapping("/insert/{value}") 
    public List<?> insertNode(@PathVariable int value) {
        return avlService.insert(value);
    }

    // CHANGED TO @GetMapping FOR EASY BROWSER TESTING
    @GetMapping("/delete/{value}") 
    public Object deleteNode(@PathVariable int value) {
        return avlService.delete(value);
    }
    
    @GetMapping("/reset")
    public void reset() {
        avlService.resetTree();
    }
    
    @GetMapping("/search/{value}")
    public List<String> searchPath(@PathVariable int value) {
        return avlService.getSearchPath(value);
    }
}