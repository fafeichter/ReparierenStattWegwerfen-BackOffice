const checkstyleTasks = {
    main: ':backend:checkstyleMain',
    test: ':backend:checkstyleTest',
    generators: ':backend:checkstyleGenerators',
};

export default {
    'src/{main,test,generators}/**/*.java': (files) => {
        const tasks = Object.entries(checkstyleTasks)
            .filter(([sourceSet]) => files.some((file) => file.includes(`/backend/src/${sourceSet}/`)))
            .map(([, task]) => task);

        return `../gradlew -p .. ${tasks.join(' ')}`;
    },
};