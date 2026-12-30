/**
 * The MIT License
 *
 * Copyright (C) 2022 Asterios Raptis
 *
 * Permission is hereby granted, free of charge, to any person obtaining
 * a copy of this software and associated documentation files (the
 * "Software"), to deal in the Software without restriction, including
 * without limitation the rights to use, copy, modify, merge, publish,
 * distribute, sublicense, and/or sell copies of the Software, and to
 * permit persons to whom the Software is furnished to do so, subject to
 * the following conditions:
 *
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 * EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF
 * MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
 * LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
 * OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package io.github.astrapi69.reflection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.module.Configuration;
import java.lang.module.ModuleFinder;
import java.lang.module.ResolvedModule;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.github.astrapi69.lang.ClassExtensions;
import io.github.astrapi69.modjenesis.Objenesis;

/**
 * The library as a module that another one requires. The other tests run on the class path, where
 * {@code module-info.java} counts for nothing.
 */
class OnTheModulePathTest
{

	private static final String MODULE = "io.github.astrapisixtynine.jobj.reflect";

	@Test
	@DisplayName("whoever requires the module gets every module it needs, without an option of the JVM")
	void everyModuleItNeeds() throws URISyntaxException
	{
		Set<String> resolved = Configuration.empty()
			.resolve(ModuleFinder.compose(ModuleFinder.ofSystem(), modules()), ModuleFinder.of(),
				Set.of(MODULE))
			.modules().stream().map(ResolvedModule::name).collect(Collectors.toSet());

		// jdk.unsupported has the ReflectionFactory and is only resolved when a module requires it
		assertTrue(resolved.containsAll(Set.of(MODULE, "modjenesis.main", "jdk.unsupported")),
			() -> "resolved: " + resolved);
	}

	@Test
	@DisplayName("from inside the module an object is made without a constructor")
	void anObjectIsMade() throws ReflectiveOperationException, URISyntaxException
	{
		ModuleLayer boot = ModuleLayer.boot();
		ModuleLayer layer = boot.defineModulesWithOneLoader(
			boot.configuration().resolve(modules(), ModuleFinder.of(), Set.of(MODULE)),
			ClassLoader.getPlatformClassLoader());
		Class<?> factory = layer.findLoader(MODULE).loadClass(InstanceFactory.class.getName());

		// Integer has no constructor without arguments
		Object made = factory.getMethod("newInstanceWithModjenesis", Class.class, Object[].class)
			.invoke(null, Integer.class, new Object[0]);

		assertEquals(MODULE, factory.getModule().getName());
		assertEquals(0, made);
	}

	/** The module and the two it requires, from where the class path has them */
	private static ModuleFinder modules() throws URISyntaxException
	{
		List<Class<?>> oneOfEach = List.of(InstanceFactory.class, ClassExtensions.class,
			Objenesis.class);
		Stream.Builder<Path> places = Stream.builder();
		for (Class<?> type : oneOfEach)
		{
			places.add(Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()));
		}
		return ModuleFinder.of(places.build().toArray(Path[]::new));
	}
}
