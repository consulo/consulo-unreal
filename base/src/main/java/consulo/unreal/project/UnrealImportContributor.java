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

import consulo.annotation.component.ComponentScope;
import consulo.annotation.component.ExtensionAPI;

/**
 * Extends what an Unreal import puts into the project - implemented by plugins whose language reads engine sources the
 * C++ setup leaves out, e.g. AngelScript, whose script types are declared by the binds in the {@code Private} sources of
 * the Angelscript engine plugin.
 */
@ExtensionAPI(ComponentScope.APPLICATION)
public interface UnrealImportContributor {
    /**
     * Whether the {@code Private} directories of an engine plugin are indexed. They are left out by default, as those of
     * {@code Engine/Source} are: a game only includes the public headers.
     */
    default boolean isPrivateSourceIndexed(UnrealEnginePlugin plugin) {
        return false;
    }
}
