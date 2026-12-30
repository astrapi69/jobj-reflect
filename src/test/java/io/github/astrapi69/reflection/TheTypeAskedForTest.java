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
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.lang.reflect.Array;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import io.github.astrapi69.test.object.enumeration.Gender;

/**
 * {@link InstanceFactory} gives an array, a map or a collection of the type it was asked for
 */
class TheTypeAskedForTest
{

	static Stream<Object> containersWithAConstructor()
	{
		return Stream.of(new TreeSet<>(Set.of("a")), new ArrayDeque<>(List.of("a")),
			new PriorityQueue<>(List.of("a")), new Vector<>(List.of("a")),
			new CopyOnWriteArrayList<>(List.of("a")), new ConcurrentHashMap<>(Map.of("a", 1)),
			new ConcurrentSkipListMap<>(Map.of("a", 1)));
	}

	static Stream<Arguments> containersWithoutAConstructor()
	{
		return Stream.of(//
			Arguments.of(Named.of("Set.of", Set.of("a")), Set.class),
			Arguments.of(Named.of("EnumSet", EnumSet.of(Gender.FEMALE)), Set.class),
			Arguments.of(
				Named.of("an unmodifiable sorted set",
					Collections.unmodifiableSortedSet(new TreeSet<>(Set.of("a")))),
				SortedSet.class),
			Arguments.of(
				Named.of("a descending set",
					new TreeSet<>(Set.of("a")).descendingSet().headSet("b", true)),
				NavigableSet.class),
			Arguments.of(
				Named.of("an unmodifiable sorted map",
					Collections.unmodifiableSortedMap(new TreeMap<>(Map.of("a", 1)))),
				SortedMap.class),
			Arguments.of(
				Named.of("a queue", Collections.asLifoQueue(new ArrayDeque<>(List.of("a")))),
				Queue.class),
			Arguments.of(Named.of("Map.of", Map.of("a", 1)), Map.class),
			Arguments.of(Named.of("List.of", List.of("a")), List.class),
			Arguments.of(Named.of("the values of a map", new TreeMap<>(Map.of("a", 1)).values()),
				Collection.class));
	}

	private static void assertEmpty(final Object container)
	{
		assertEquals(0,
			container instanceof Map<?, ?> map ? map.size() : ((Collection<?>)container).size());
	}

	@ParameterizedTest(name = "{0}")
	@ValueSource(classes = { String[].class, int[][].class, String[][].class, int[].class })
	@DisplayName("a new array is of the given array class and has the given length")
	void newArray(final Class<?> arrayClass)
	{
		Object made = InstanceFactory.newArray(arrayClass, 2);

		assertEquals(arrayClass, made.getClass());
		assertEquals(2, Array.getLength(made));
	}

	@ParameterizedTest
	@MethodSource("containersWithAConstructor")
	@DisplayName("a map or collection with a constructor gives an empty one of its own class")
	void ofItsOwnClass(final Object container)
	{
		Object made = InstanceFactory.newGenericOptionalInstance(container).orElseThrow();

		assertEquals(container.getClass(), made.getClass());
		assertEmpty(made);
	}

	@ParameterizedTest(name = "{0}: {1}")
	@MethodSource("containersWithoutAConstructor")
	@DisplayName("one without a constructor gives an empty one of the same kind")
	void ofTheSameKind(final Object container, final Class<?> kind)
	{
		Object made = InstanceFactory.<Object> newGenericOptionalInstance(container).orElseThrow();

		assertInstanceOf(kind, made);
		assertEmpty(made);
	}
}
