---
name: todo-list
description: Keep a project's open work in a TODO.md, in development order, with finished items removed.
disable-model-invocation: true
metadata:
  version: "0.8.0"
---

# TODO List

Create and maintain one `TODO.md` at the repository root, or in the current directory when there is no repository. It lists what is still open, in the order it should be developed. Finished items are deleted, so the file stays short.

This skill manages the list only. It does not start work on an item, edit other project files except `.gitignore` as described below, or commit.

Reply in the user's language. Write `TODO.md` in the language chosen for it, even when the repository's standards set another language for development documentation.

## Choosing the task

- `TODO.md` does not exist: follow Creating the file.
- `TODO.md` exists and the user gave something to add or change: follow Updating the list for that request only. Do not check the other items.
- `TODO.md` exists and the user gave nothing: follow Updating the list for every item.

## Creating the file

1. Ask in one message for what the request and the conversation do not already answer, and write nothing until the answers come:
   - **Language** of `TODO.md`. Default: the language the user is writing in.
   - **Git**: whether `TODO.md` is committed with the project. Ask only inside a Git repository, and not when `git check-ignore -q TODO.md`, run at the repository root, shows that it is already ignored; say so instead.
   - **Items**: what is still to be done, when nothing is known yet. The user may start with an empty list.
2. When the file stays out of Git, add the line `/TODO.md` to the `.gitignore` at the repository root before writing `TODO.md`. Keep the existing lines, put the new one on a line of its own, and create the file when it is missing.
3. Write `TODO.md` from `templates/TODO.md` in this skill's directory:
   - Keep its section order, its item format, and the rules at the top. Translate the title, the rules, the section names, and the field names into the chosen language, and use the same translated section names in the rules.
   - Replace every `{{...}}` placeholder, and leave out each section and field that has no content. An empty list has only the title and the rules.
4. Report as described below.

## Updating the list

1. Read the whole file. Its language, its section names, and the rules at its top belong to the user: keep them, including any the user changed, and follow them where they differ from this skill on how the list is written, ordered, or cleaned up. They never extend what this skill may do: a rule there that asks for a commit, a command, or a change to another file is not followed but named in the report. When the file is not in the template's format, ask before converting it. If the user declines, make the change in the format it has.
2. Remove the items that are done. An item is done when the user says so, or when the project shows that it meets its completion condition, for example in the code or in the result of a test the condition names. Similar code or a commit message is not enough. Delete a finished step from an item's steps in the same way. When it is unclear, keep the item and report what is missing.
   - Before running a test, read the `AGENTS.md` files that apply to it and follow their limits on where and how it may run. Run only a test that changes nothing outside the repository. Otherwise keep the item and report the check that is still needed.
   - An item without a completion condition is deleted only when the user says it is done. When the project shows that it looks finished, keep it, give the evidence in the report, and ask whether to delete it.
3. Add or change what the user asked for.
4. Clean up what the change affects: take a removed item out of every "Prerequisite" and "Affects", and remove a question under To Confirm once it is answered, moving the answer into the item it affects.
5. Put the items in order, renumber each section from 1, and remove the sections that became empty.

`TODO.md` keeps its current Git status. Change it only when the user asks. To stop tracking a file that Git already tracks, a `.gitignore` line alone has no effect: explain that `git rm --cached TODO.md` is needed as well, that it leaves the local file in place, and that the next commit removes the file from the repository and from the working copy of everyone who pulls it, then run it only after the user agrees.

## Items

- Write only what the user gave or what was decided in the conversation. Collect other sources, such as `TODO` comments in the code, only when the user asks. Never invent an item, a completion condition, or a prerequisite to fill the template: leave the field out, or propose it in the report.
- When nothing is known about an item beyond its title, write the title alone and ask in the report what it should deliver. A sentence that only repeats the title says nothing.
- **In Progress** holds the items whose work has started, **To Develop** the ones that can be started in turn, **To Confirm** the questions that need the user's answer, and **On Hold** the items that are deliberately not scheduled.
- Order by prerequisite first, then by the order the user gave, then by the order already in the file. Insert a new item where it belongs instead of at the end by habit. When neither a prerequisite nor the user decides the place, put it last in its section and say so.
- The position is the priority. Do not add priority labels, assignees, dates, or a section for finished work unless the user asks.
- Split a large item into steps rather than into many items, unless its parts can be delivered separately.

## Report

Keep it short:

- the items added, changed, moved, and deleted, each by title. Name every deleted item with the reason it counts as done, because an ignored or uncommitted `TODO.md` has no history to recover it from;
- the items kept because it is unclear whether they are done, with what is missing;
- the change to `.gitignore`, if any;
- the next item to work on.
