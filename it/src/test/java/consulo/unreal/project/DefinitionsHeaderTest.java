/*
 * Copyright 2013-2026 consulo.io
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package consulo.unreal.project;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * UnrealBuildTool writes function-like macros into the definitions header too, e.g. the empty
 * {@code IMPLEMENT_ENCRYPTION_KEY_REGISTRATION()} which {@code IMPLEMENT_PRIMARY_GAME_MODULE} expands to. Skipped, they
 * left that expansion with an unknown call and the module's source file with a parse error.
 *
 * @author VISTALL
 * @since 2026-11-28
 */
public class DefinitionsHeaderTest {
    @Test
    public void functionLikeMacrosKeepTheirParameterList(@TempDir Path directory) throws IOException {
        Path header = directory.resolve("Definitions.MmoClient.h");
        Files.writeString(header, String.join("\n",
            "#define UE_GAME 1",
            "#define IMPLEMENT_ENCRYPTION_KEY_REGISTRATION() ",
            "#define IMPLEMENT_SIGNING_KEY_REGISTRATION() ",
            "#define MMOCLIENT_API DLLEXPORT",
            "#define UE_TWO(a,b) a + b",
            "#define BROKEN(a",
            ""));

        UnrealCompileSettings settings = new UnrealCompileSettings();
        DefinitionsHeader.read(header, List.of(), settings, new HashSet<>());

        Map<String, String> defines = settings.getDefines();
        assertEquals("1", defines.get("UE_GAME"));
        assertEquals("", defines.get("IMPLEMENT_ENCRYPTION_KEY_REGISTRATION()"));
        assertEquals("", defines.get("IMPLEMENT_SIGNING_KEY_REGISTRATION()"));
        assertEquals("DLLEXPORT", defines.get("MMOCLIENT_API"));
        assertEquals("a + b", defines.get("UE_TWO(a,b)"));
        assertFalse(defines.containsKey("BROKEN"), "an unterminated parameter list is not a define");
        assertFalse(defines.keySet().stream().anyMatch(name -> name.startsWith("BROKEN")), "defines: " + defines);
    }
}
