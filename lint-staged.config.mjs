/** @type {import('lint-staged').Configuration} */
export default {
    // A function stops lint-staged from appending the staged file paths to the command.
    '*': () => 'betterleaks git . --ignore-file .betterleaksignore',
};