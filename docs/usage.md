# Usage

The skill is used by asking the agent, inside the target repository, to create or update its standards, with the prompt given in the [README](../README.md#usage). It first reads the repository: its manifests and source layout, any existing standards and `AGENTS.md` files, and the formatter, linter, and compiler configuration in use. It then asks one compact batch of questions about the decisions it cannot infer from that evidence. Items left unanswered take the defaults shown with each question.

## Creating and Updating Standards

A repository without standards is set up in create mode, which writes the structure described in [Generated Files](generated-files.md). In a repository that already has standards the skill works in update mode. It re-scans the repository, keeps valid rules and explicit earlier decisions, and neither assumes that existing files came from the skill nor rewrites documents that need no change. Existing standards usually record choices a team made deliberately, so an update that regenerated them would discard that work.

## Changing Individual Rules

A single rule is changed by asking for it directly, for example "add a rule to the web app's testing standard that ...". The skill places the rule in the standard that owns the topic without repeating the setup questions, and switches to the full workflow only when the change requires it, such as adding an application. When a tool the application already configures can enforce the rule, the skill offers to enable it in that tool instead of writing prose, as [Design Principles](design-principles.md#tooling-before-prose) explains.

## Making Existing Code Easier to Read

Setup writes standards and tooling and never changes application source code, so code written before the standards were adopted or updated keeps its layout. Agents copy the style of the code around them, which lets cramped code spread: long blocks with no paragraphs, where declarations, conditions, loops, and the result run together. A formatter does not fix this, because it keeps the blank lines it finds and adds none. For TypeScript projects that use the profile's ESLint configuration, its rule requires some of the missing blank lines between statements, and `verify` fails on existing code until they exist; `format` adds them across the project. Deciding where the blocks of a function begin and end takes judgment.

The `space-code` skill does that work. Update the standards first, so that the agent works under the current rules, then run the skill on one directory or module at a time:

```text
/space-code src/
```

A plugin install namespaces the command as `/project-standards:space-code`, and in Codex the skill is mentioned as `$space-code`. The skill needs a scope: when none is given it asks first and does nothing until it is answered, and before it changes anything it states the directories or files it will change. It runs only when it is invoked by name and never on its own initiative.

It reads the repository's `AGENTS.md` and the formatter and linter configuration, so that the blank lines it adds satisfy them, and it separates the blocks of each function, such as variable declarations, conditions, loops, and the final `return`, leaving alone the code that already reads well. Blank lines are the only change: no logic, indentation, names, comments, import order, or line breaks, no refactoring, and no bug fixes. It then checks that nothing else changed and runs the repository's formatting, lint, type, and build checks without letting them write files. It does not run the tests and does not commit.

Review the result with `git diff HEAD -- <scope>`, which shows the blank lines. `git diff HEAD --ignore-blank-lines -- <scope>` must print nothing. The skill never adds a blank line inside a here-document or a multi-line string, which that diff cannot show, so run the project's tests before committing if the scope contains any. Commit each batch apart from feature work so that `git blame` stays useful, or add the commit to `.git-blame-ignore-revs`.

## Keeping a TODO List

The `todo-list` skill keeps a project's open work in one `TODO.md` at the repository root. It is optional and independent of the standards: it runs only when it is invoked by name, and setup neither installs a `TODO.md` nor mentions one in `AGENTS.md`.

```text
/todo-list
/todo-list add CSV export for the order list
```

A plugin install namespaces the command as `/project-standards:todo-list`, and in Codex the skill is mentioned as `$todo-list`. When there is no `TODO.md`, the skill asks for the language of the file, whether to commit it to Git, and the first items, unless the request already answers them. A file that stays out of Git is added to `.gitignore`. Later runs keep the language and the Git status of the file. Without an instruction, a run checks every item against the project; with one, it changes only what was asked.

The file follows a fixed [template](../skills/todo-list/templates/TODO.md). Its sections are In Progress, To Develop, To Confirm for questions that need an answer, and On Hold for work that is deliberately not scheduled, and a section without content is left out. The position of an item is its priority, so there are no priority labels. A few rules at the top of the file tell an agent that opens it without the skill how to maintain it.

A finished item is deleted instead of checked off, but only when the user says it is done or the project shows that it meets its completion condition. For an item without a condition that looks finished, the skill asks first. It runs a test to check a condition only within the limits that `AGENTS.md` sets, and only when the test changes nothing outside the repository. Every run reports what it deleted, because a `TODO.md` outside Git has no history to recover an item from. Since nothing runs the skill automatically, run it after finishing work to bring the list up to date.

## Settings

The `project-standards` skill asks only about settings it cannot infer from the repository.

| Setting | Default |
| --- | --- |
| Documentation root | `docs/` |
| Language of development documentation | `en-US` |
| Git commit message language | `en-US` |
| Claude Code `CLAUDE.md` adapters | `No`; `Yes` when `.claude/` or a `CLAUDE.md` without an adapter shows Claude Code in use; kept without asking when already enabled |
| Toolchain profile | `Apply` in create mode, `Skip` in update mode |
| Coding style | `Recommended` where a toolchain profile exists, otherwise `Automatic`; overridable per application |
| [Code-comment policy](../skills/project-standards/references/setup-workflow.md#code-comment-policy) | `Full` (or `Concise`, `None`, `Custom`) |
| Testing policy | none; asked for each software application unless already defined |

`AGENTS.md` and the standards files are always written in `en-US`; the language setting applies to other development documentation. New development documentation may be created by default. An explicit request not to create it suppresses only new documents: it never disables the standards themselves or the rules for maintaining existing documentation.

## Keeping the Skill Current

Generated `AGENTS.md` files tell agents to load the skill before editing documentation, so standards are always changed under the current rules. In each task the skill checks for a newer stable release, looking it up at most once every 24 hours, updates itself without asking, and reports which version is in use. If the skill is not installed, the agent asks before installing it. The root `AGENTS.md` carries a version stamp; when it is older than the installed skill, the skill offers to run update mode and never rewrites files because of the stamp alone.

The check is a Python 3 script that uses only the standard library, and a failed check never blocks the task. A skill installed through a plugin or a git checkout is not replaced in place and must be updated with the plugin manager or `git`. Setting `PROJECT_STANDARDS_NO_UPDATE` to any non-empty value disables the check.

The `space-code` and `todo-list` skills have no version check of their own and are not replaced by this update: the skills installer or the plugin manager updates them with the rest of the package.
