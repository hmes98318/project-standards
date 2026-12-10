---
name: space-code
description: Tidy the cramped code in a scope you name to make it easier to read, without changing what it does.
disable-model-invocation: true
metadata:
  version: "0.6.1"
---

# Space Code

Make the code in the scope the user names easier to read. Code written by an LLM often arrives as one cramped block, with variable declarations, conditions, loops, and the result running together and nothing to show where one step ends and the next begins. This skill adds the missing paragraphs, and only the paragraphs.

The scope is the directory or files given after the skill name. When none was given, ask for one and take no other action until the answer comes; never default to the whole repository. Once the scope is known, state it to the user, as the directories or files that will be changed, before changing anything.

Reply in the user's language. Code and comments stay in the language they are already written in.

## What changes

Only blank lines are added, and each one is completely empty, with no indentation. Nothing else changes: not the logic, not the indentation, the names, the comments, the import order, the line breaks, or the quoting, and no refactoring and no bug fixes. A bug noticed on the way is mentioned in the report, never fixed.

A blank line must separate two blocks that differ. Judge each function on its own, leave the ones that already read well untouched, and never add a blank line for its own sake.

## Process

1. Find the rules the result must obey:
   - Read every `AGENTS.md` from the scope up to the repository root, and the standards they route to for the scope; where they differ, the nearest one decides. Note the Readability rules and the commands that check formatting, lint, types, or the build.
   - Read the formatter and linter configuration that applies to the scope, such as Prettier, ESLint, Biome, Black, Ruff, gofmt, rustfmt, shfmt, or `.editorconfig`, for what it says about blank lines: where one is required, how many in a row are allowed, and where none may appear. These rules win over the placement below.
2. Check `git status` for the scope. When a file in it has uncommitted changes or is untracked, tell the user and ask before continuing, because the change should be reviewable on its own and the check in step 4 needs HEAD as its baseline. When the scope is not in a git repository, or the repository has no commit yet, copy the scope to a temporary directory before step 3, and wherever this skill names `git diff HEAD -- <scope>` use `diff -r <copy> <scope>`, with `-B` added for the form that has `--ignore-blank-lines`.
3. Go through the scope one file at a time and one function at a time, reading each function as a newcomer to the code would, and add blank lines as the section below describes. Do not run a formatter or a linter that rewrites files, because it changes more than blank lines.
4. Check the result:
   - `git diff HEAD --ignore-blank-lines -- <scope>` must print nothing. That check cannot see a blank line inside a here-document or a multi-line string, so in every file that contains one, read its added blank lines (`git diff HEAD -U1 -- <file>` shows each with its neighbours) and confirm that none falls between the delimiters.
   - Run the commands that check formatting, lint, types, or the build, in a mode that does not modify source files, never one that rewrites them; send build output to a temporary location or one the repository ignores. A failure on a blank line you added is yours: move or remove that line. A failure that asks for a blank line, such as a lint rule that requires one before a `return`, is fixed by adding it, even when the failure was there before you started. Report any other failure, which you did not cause, and leave it.
   - The tests need not run, since nothing but blank lines changed.
5. Do not commit.
6. Report to the user:
   - the scope, and the number of blank lines added per file;
   - the rules from step 1 that shaped the placement, in one line;
   - the files and functions left alone, each with the reason in a few words;
   - the results of the checks in step 4, and which failures were already there;
   - the bugs noticed, one line each;
   - how to review: `git diff HEAD -- <scope>` shows the blank lines, and `git diff HEAD --ignore-blank-lines -- <scope>` prints nothing.

## Where a blank line goes

Separate:

- a group of variable declarations from the code that follows it;
- a condition (`if`, `switch`, `case`, `try`) from the code before and after it, when it spans several lines;
- a loop from the code before and after it;
- the final `return`, `exit`, `throw`, or result statement from the work before it, when the function is more than a few lines long;
- the phases of a function body, such as preparing inputs, performing the action, and building the result;
- a comment that introduces a new step from the code above it; the comment stays attached to the code below it, so the blank line goes above the comment, never between the comment and its code;
- top-level definitions (functions, classes) from each other.

Keep together:

- a statement and the check or use that is tightly coupled to it, such as a command and the test of its status, or a declaration and its first use;
- statements that form one step, such as a run of similar assignments or calls;
- a short function that does one thing: it needs no blank line at all.

## Never

- Add a blank line inside a construct where blank lines are part of the content: a here-document, a multi-line string or template literal, a docstring, a YAML block scalar, or a statement written over several lines such as an array, an object, or a call.
- Add a blank line right after an opening line (`{`, `do`, `then`, a function signature) or right before a closing one.
- Add two blank lines in a row, unless a rule from step 1 asks for them (PEP 8 and Black do between top-level definitions).
- Remove a blank line that is already there.
- Change a character that is not a blank line.
- Touch generated or vendored code, or files outside the scope.
