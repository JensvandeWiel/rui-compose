// The app's own program, which starts Java inside itself. macOS goes by the SDK this is built with, not by the JDK's,
// to decide how a window looks.
#include <dlfcn.h>
#include <mach-o/dyld.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/param.h>

typedef int (*Launch)(int, char **, int, const char **, int, const char **, const char *, const char *, const char *,
                      const char *, unsigned char, unsigned char, unsigned char, int);

#define ARGUMENTS 256

static int fail(const char *what) {
    fprintf(stderr, "rui gallery: %s\n", what);
    return 1;
}

int main(void) {
    char executable[MAXPATHLEN];
    uint32_t size = sizeof(executable);
    if (_NSGetExecutablePath(executable, &size) != 0) return fail("the path is too long");
    char *slash = strrchr(executable, '/');
    if (!slash) return fail("no folder");
    *slash = '\0';

    // One argument of `java` per line; the build writes it.
    char path[MAXPATHLEN];
    snprintf(path, sizeof(path), "%s/../Resources/java.args", executable);
    FILE *file = fopen(path, "r");
    if (!file) return fail("java.args is missing");

    static char *arguments[ARGUMENTS];
    int count = 0;
    char *line = NULL;
    size_t capacity = 0;
    ssize_t length;
    while ((length = getline(&line, &capacity, file)) > 0 && count < ARGUMENTS - 1) {
        if (line[length - 1] == '\n') line[length - 1] = '\0';
        arguments[count++] = strdup(line);
    }
    free(line);
    fclose(file);
    if (count < 2) return fail("java.args is empty");

    // The first line is the JDK.
    snprintf(path, sizeof(path), "%s/lib/libjli.dylib", arguments[0]);
    void *library = dlopen(path, RTLD_NOW);
    if (!library) return fail(dlerror());
    Launch launch = (Launch)dlsym(library, "JLI_Launch");
    if (!launch) return fail("JLI_Launch is missing");
    arguments[0] = "java";
    return launch(count, arguments, 0, NULL, 0, NULL, "", "", "java", "java", 0, 0, 0, 0);
}
