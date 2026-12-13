import java.util.ArrayList;
import java.util.List;

public class SkillMatcher {
    List<String> acquired = new ArrayList<>();
    List<String> missing = new ArrayList<>();
    int match;

    SkillMatcher(String[] required, String mySkills) {
        // Split "Java, OOP" into separate words
        String[] mine = mySkills.split(",");

        for (String skill : required) {
            boolean found = false;
            for (String s : mine) {
                if (s.trim().equalsIgnoreCase(skill)) {
                    found = true;
                }
            }

            if (found) {
                acquired.add(skill);
            } else {
                missing.add(skill);
            }
        }

        match = acquired.size() * 100 / required.length;
    }
}