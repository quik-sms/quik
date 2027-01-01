# Contributing
Contributions are greatly appreciated! There are many ways to contribute to this repository:
* [Submit Issues](#submit-issues)
* [Test Latest Versions](#test-latest-versions)
* [Translate](#translate)
* [Update the Wiki](#update-the-wiki)
* [Fix Bugs](#fix-bugs)
* [Add Features](#add-features)


## Submit Issues
A great bug report contains a description of the problem and steps to reproduce the problem. We need to know what we're looking for and where to look for it.
When reporting a bug, please make sure to provide the following information:
* Steps to reproduce the issue
* QUIK version
* Device / OS information


## Test Latest Versions
To do this, navigate to the release tab in this repository and click on releases. There are two types of releases in QUIK. The first is the `Latest Release`. This is the version that is distributed over the app stores. The other type is `Pre-Release`, which contains the latest features and may have bugs. To install this, download the APK from the release tab and install it on your phone. (Instructions can be found in the wiki for a more detailed explanation).
Once you have done this, simply use the app as normal, and report any bugs you come across.


## Translate
To translate this app join our [Weblate project](https://hosted.weblate.org/engage/quik/). From here you can begin editing strings on the web. We have a few guidelines for translations:
* Insert a backslash `\` before any apostrophe `'` or quotes `"`.
* Use a backtick `` ` `` instead of single quotes.
* Follow the punctuation in the English strings as much as possible. For example, don't add a `.` when there is none in the original strings.
* If you are unsure of a translation, consider using a suggestion rather than translating the string. That way other translators can review it.

We recommend checking out the [Weblate documentation](https://docs.weblate.org/en/latest/index.html), and if you need any help please open an issue.


## Update the Wiki
To update the wiki, simply navigate to the [wiki tab](https://github.com/octoshrimpy/quik/wiki) in this repository, find the file that you want to edit, and click `Edit Page`. Edit and commit your change. For more sizable changes, or feedback and questions, please comment in [this discussion](https://github.com/octoshrimpy/quik/discussions/174).


## Fix Bugs
1. Find a bug that needs fixing.
2. Check for duplicates / resolved issues within the issues tab.
    - Create new issue only if not already existing.
3. Fork the repository.
4. Create a new branch, named according to issue you are fixing.
5. Make your change.
6. Test your change, either by building an APK or running on an emulator.
7. Submit a pull request with your change.

**We have a build action on each pull request.**\
**If build fails, please edit the pull request in order to make the build succeed.**


## Add Features
1. Check for duplicates / resolved within issues tab.
    - Submit the feature request only if not already existing.
2. Fork the repository.
3. Create a new branch, named according to the request you are implementing.
4. Make your change.
    - **Note: Please make sure to provide detailed comments within your code to make reviewers and future contributors' lives easier.**
5. Test your change, either by building an APK or running on an emulator.
6. Submit a pull request with your change.

**We have a build action on each pull request.**\
**If build fails, please edit the pull request in order to make the build succeed.**

## Merge Requirements

### Commit Messages
We use the [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/) standard for our commit messages, so please follow these guidelines as much as possible. In addition, please try to keep your commits atomic and as clear and specific as possible. The following scopes are recommended:
- backup
- blocking
- build
- ci
- compose
- contacts
- conversations
- data
- di
- docs
- domain
- gallery
- i18n
- notif
- reaction
- scheduled
- settings
- smsmms
- ui

When in doubt just take a look at the commit history, or ask us. We are happy to help.

## Git Hooks (Optional but Recommended)
We enforce code style (KtLint via Spotless) and code quality (Android Lint) on all Pull Requests. To catch these errors locally before you push, you can install our pre-commit hook:

```bash
./gradlew installGitHooks
```

If the installation fails, you may need to manually specify the Java version for Gradle. This can be done by editing `gradle.properties` with the following:

```
org.gradle.java.home=/path/to/jdk17
```

Once installed, the hook will:
1. **Auto-fix formatting:** It will run `spotlessApply` and automatically stage the fixes for you (unless you are doing a partial commit with `git add -p`, in which case it will safely abort to protect your unstaged changes).
2. **Check for bugs:** It will run Android Lint and block the commit if any errors are found, pointing you to the report.

*(If you ever need to bypass the hook in an emergency, use `git commit --no-verify`).*


## Helpful Tips
### Understand the Codebase
[![Ask DeepWiki](https://deepwiki.com/badge.svg)](https://deepwiki.com/octoshrimpy/quik)

Feel free to use [deepwiki LLM](https://deepwiki.com/octoshrimpy/quik) to understand the code structure before contributing and explore the implementation interactively.

### Getting Your Pull Request Merged
When submitting a pull request, please be as detailed as possible in your reasoning for the change, what you changed and how you tested it. \
In addition, please try to keep pull requests atomic and singularly focused. Submitting large pull requests that have multiple changes or touch multiple code paths are much more difficult to review and may be asked to be split apart.

### Open Draft Pull Requests
If you are stuck or in the middle of a larger code change, open up a draft pull request. That way you can receive help and suggestions while you are developing. \
If you are stuck on something specific open up that draft PR, or hop on over to [matrix](https://matrix.to/#/#quik-sms:matrix.org) for suggestions.


### Set Java Version
When building QUIK, make sure to download JDK 17 and specify an installation path for it. In Android Studio, you can do that in `Settings` > `Build, Execution, Deployment` > `Build Tools` > `Gradle`.
