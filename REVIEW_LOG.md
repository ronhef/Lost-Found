# Review log

## 1 · Gradle files copied from an earlier project

- **What the agent got wrong:** its work plan took the Gradle files from the folder of an earlier project, instead of creating a new project in Android Studio.
- **How we noticed:** we read the agent's work plan before approving it, and this step looked suspicious.
- **How we fixed it:** we pointed the agent to the suspicious step and told it to check the lecture summaries and base its plan on them. Lecture 1 says Android Studio creates the project and the agent builds the features, so we created a new project with the Empty Activity template.
