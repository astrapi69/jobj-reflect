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

import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

import io.github.astrapi69.lang.ClassExtensions;
import io.github.astrapi69.lang.ClassType;
import io.github.astrapi69.modjenesis.Objenesis;
import io.github.astrapi69.modjenesis.ObjenesisException;
import io.github.astrapi69.modjenesis.ObjenesisStd;
import lombok.NonNull;

/**
 * The class {@link InstanceFactory} provides utility methods for create new instances
 */
public final class InstanceFactory
{
	private static final Logger log = Logger.getLogger(InstanceFactory.class.getName());

	private InstanceFactory()
	{
	}

	/**
	 * Factory method for create a new instance from the given {@link String} object that represents
	 * the fully qualified name of the class that have to be instantiated. <br>
	 *
	 * @param <T>
	 *            the generic type
	 * @param fullyQualifiedClassName
	 *            The fully qualified name of the class
	 * @param initArgs
	 *            an optional array of objects to be passed as arguments to the constructor call
	 * @return the new instance or null if there is no such class or the attempt to instantiate
	 *         failed
	 */
	public static <T> T newInstance(final @NonNull String fullyQualifiedClassName,
		Object... initArgs)
	{
		Optional<T> objectOptional = newOptionalInstance(fullyQualifiedClassName, initArgs);
		return objectOptional.orElse(null);
	}

	/**
	 * Factory method for create a new instance from the given {@link String} object that represents
	 * the fully qualified name of the class that have to be instantiated. <br>
	 *
	 * @param <T>
	 *            the generic type
	 * @param fullyQualifiedClassName
	 *            The fully qualified name of the class
	 * @param initArgs
	 *            an optional array of objects to be passed as arguments to the constructor call
	 * @return an {@link Optional} object that contains the new instance or is empty if the attempt
	 *         to instantiate failed
	 */
	@SuppressWarnings("unchecked")
	public static <T> Optional<T> newOptionalInstance(final @NonNull String fullyQualifiedClassName,
		Object... initArgs)
	{
		try
		{
			Class<T> aClass = (Class<T>)ClassExtensions.forName(fullyQualifiedClassName);
			return newOptionalInstance(aClass, initArgs);
		}
		catch (ClassNotFoundException e)
		{
			log.log(Level.FINE, "Failed to create new instance with ClassExtensions.forName("
				+ fullyQualifiedClassName + ")", e);
			return Optional.empty();
		}
	}

	/**
	 * Creates a new array instance from the same type as the given {@link Class} and the given
	 * length
	 *
	 * @param <T>
	 *            the generic type
	 * @param cls
	 *            the component type class object
	 * @param length
	 *            the length of the array
	 * @return the new array instance
	 */
	@SuppressWarnings("unchecked")
	public static <T> T[] newArrayInstance(final @NonNull Class<T> cls, final int length)
	{
		return (T[])Array.newInstance(cls, length);
	}

	/**
	 * Creates a new array instance of the given array {@link Class} and the given length
	 *
	 * @param cls
	 *            the array class object
	 * @param length
	 *            the length of the array
	 * @return the new array instance of the given array {@link Class} and the given length
	 */
	public static Object newArray(final @NonNull Class<?> cls, final int length)
	{
		if (!cls.isArray())
		{
			return null;
		}
		return Array.newInstance(cls.getComponentType(), length);
	}

	/**
	 * Creates a new empty array instance from the given source array the length of the given source
	 * array
	 *
	 * @param <T>
	 *            the generic type
	 * @param source
	 *            the source array
	 * @return the new empty array instance
	 */
	@SuppressWarnings("unchecked")
	public static <T> T[] newEmptyArrayInstance(final @NonNull T[] source)
	{
		return (T[])newArrayInstance(source.getClass().getComponentType(), 0);
	}

	/**
	 * Creates a new instance from the same type as the given object. A map or a collection is empty
	 * and made with the constructor for no arguments; when its class has none to call, as the one
	 * {@link List#of()} gives, it is one of the same kind: a sorted set for a sorted set, a set for
	 * a set, a queue for a queue, a sorted map for a sorted map. An array has the length of the
	 * given one.
	 *
	 * @param <T>
	 *            the generic type
	 * @param object
	 *            the object
	 * @param initArgs
	 *            an optional array of objects to be passed as arguments to the constructor call
	 * @return the new instance
	 */
	@SuppressWarnings("unchecked")
	public static <T> Optional<T> newGenericOptionalInstance(final @NonNull T object,
		Object... initArgs)
	{
		Class<?> clazz = object.getClass();
		ClassType classType = ClassExtensions.getClassType(clazz);
		switch (classType)
		{
			case MAP :
				return Optional.of((T)newEmptyContainer(clazz, () -> newMapLike(clazz)));
			case COLLECTION :
				return Optional.of((T)newEmptyContainer(clazz, () -> newCollectionLike(clazz)));
			case ARRAY :
				int length = Array.getLength(object);
				return Optional.of((T)Array.newInstance(clazz.getComponentType(), length));
			default :
				return newOptionalInstance((Class<T>)object.getClass(), initArgs);
		}
	}

	private static Object newEmptyContainer(final Class<?> clazz, final Supplier<?> sameKind)
	{
		try
		{
			return newInstanceWithClass(clazz);
		}
		catch (ReflectiveOperationException e)
		{
			log.log(Level.FINE, e, () -> ClassExtensions.getName(clazz)
				+ " has no constructor to call, so an empty one of the same kind is made");
			return sameKind.get();
		}
	}

	private static Map<?, ?> newMapLike(final Class<?> clazz)
	{
		return SortedMap.class.isAssignableFrom(clazz) ? new TreeMap<>() : new HashMap<>();
	}

	private static Collection<?> newCollectionLike(final Class<?> clazz)
	{
		if (SortedSet.class.isAssignableFrom(clazz))
		{
			return new TreeSet<>();
		}
		if (Set.class.isAssignableFrom(clazz))
		{
			return new HashSet<>();
		}
		if (Queue.class.isAssignableFrom(clazz))
		{
			return new LinkedList<>();
		}
		return new ArrayList<>();
	}

	/**
	 * Factory method for create a new instance from the same type as the given {@link Class}. First
	 * try is over the class and second try is with objenesis, which makes an instance without a
	 * constructor and is therefore only made when no argument is given. <br>
	 * <br>
	 * Note: if none of the tries could create an instance null will be returned.
	 *
	 * @param <T>
	 *            the generic type
	 * @param clazz
	 *            the Class object
	 * @param initArgs
	 *            an optional array of objects to be passed as arguments to the constructor call
	 * @return the new instance or null if none could be created
	 */
	public static <T> T newInstance(final @NonNull Class<T> clazz, Object... initArgs)
	{
		return newOptionalInstance(clazz, initArgs).orElse(null);
	}

	/**
	 * Factory method for create a new instance from the same type as the given {@link Class}. First
	 * try is over the class and second try is with objenesis, which makes an instance without a
	 * constructor and is therefore only made when no argument is given. <br>
	 * <br>
	 * Note: if none of the tries could create an instance the returned {@link Optional} is empty.
	 *
	 * @param <T>
	 *            the generic type
	 * @param clazz
	 *            the Class object
	 * @param initArgs
	 *            an optional array of objects to be passed as arguments to the constructor call
	 * @return an {@link Optional} object that contains the new instance or is empty if none could
	 *         be created
	 */
	public static <T> Optional<T> newOptionalInstance(final @NonNull Class<T> clazz,
		Object... initArgs)
	{
		Optional<T> objectOptional = forceNewOptionalInstanceWithClass(clazz, initArgs);
		boolean argumentsGiven = initArgs != null && initArgs.length > 0;
		return objectOptional.isPresent() || argumentsGiven
			? objectOptional
			: forceNewOptionalInstanceWithModjenesis(clazz);
	}

	private static <T> Optional<T> forceNewOptionalInstanceWithClass(final @NonNull Class<T> clazz,
		Object... initArgs)
	{
		Optional<T> objectOptional = Optional.empty();
		try
		{
			objectOptional = Optional.of(newInstanceWithClass(clazz, initArgs));
		}
		catch (Exception e)
		{
			log.log(Level.INFO, "Failed to create new instance with newInstanceWithClass("
				+ ClassExtensions.getName(clazz) + ", initArgs)", e);
		}
		return objectOptional;
	}

	private static <T> Optional<T> forceNewOptionalInstanceWithModjenesis(
		final @NonNull Class<T> clazz)
	{
		try
		{
			return Optional.of(newInstanceWithModjenesis(clazz));
		}
		catch (ObjenesisException | IllegalArgumentException e)
		{
			log.log(Level.FINE, e, () -> "There is no instance of " + ClassExtensions.getName(clazz)
				+ ", not even one made without a constructor");
			return Optional.empty();
		}
	}

	/**
	 * Creates a new instance from the same type as the given {@link Class} without calling a
	 * constructor, so the fields of it hold their default values. No constructor is there to take
	 * an argument, so {@link #newInstanceWithClass(Class, Object...)} is the way for those who have
	 * one
	 *
	 * @param <T>
	 *            the generic type
	 * @param clazz
	 *            the Class object
	 * @param initArgs
	 *            has to be empty or null
	 * @return the new instance
	 * @throws ObjenesisException
	 *             is thrown if arguments are given or the instance can not be made
	 */
	public static <T> T newInstanceWithModjenesis(final @NonNull Class<T> clazz, Object... initArgs)
	{
		if (initArgs != null && initArgs.length > 0)
		{
			throw new ObjenesisException("An instance of " + clazz.getName()
				+ " is made without a constructor, which leaves nothing to take the "
				+ initArgs.length + " argument(s) given; newInstanceWithClass calls a constructor");
		}
		Objenesis objenesis = new ObjenesisStd();
		return objenesis.getInstantiatorOf(clazz).newInstance();
	}

	/**
	 * Creates a new instance from the same type as the given {@link Class}. The interfaces
	 * {@link Map}, {@link Set}, {@link List} and {@link Queue} have a default implementation, an
	 * array gets the length 3, and every other class is made with its constructor.
	 *
	 * @param <T>
	 *            the generic type
	 * @param clazz
	 *            the Class object
	 * @param initArgs
	 *            an optional array of objects to be passed as arguments to the constructor call
	 * @return the new instance
	 * @throws InstantiationException
	 *             is thrown if this {@code Class} represents an abstract class, an interface, an
	 *             array class, a primitive type, or void; or if the class has no default
	 *             constructor; or if the instantiation fails for some other reason
	 * @throws IllegalAccessException
	 *             is thrown if the class or its default constructor is not accessible
	 * @throws NoSuchMethodException
	 *             is thrown if a matching method is not found
	 * @throws InvocationTargetException
	 *             is thrown if the underlying constructor throws an exception
	 */
	@SuppressWarnings("unchecked")
	public static <T> T newInstanceWithClass(final @NonNull Class<T> clazz, Object... initArgs)
		throws InstantiationException, IllegalAccessException, NoSuchMethodException,
		InvocationTargetException
	{
		ClassType classType = ClassExtensions.getClassType(clazz);
		switch (classType)
		{
			case MAP :
				if (clazz.equals(Map.class))
				{
					return (T)new HashMap<>();
				}
				break;
			case COLLECTION :
				if (clazz.equals(Set.class))
				{
					return (T)new HashSet<>();
				}
				if (clazz.equals(List.class))
				{
					return (T)new ArrayList<>();
				}
				if (clazz.equals(Queue.class))
				{
					return (T)new LinkedList<>();
				}
				break;
			case ARRAY :
				int length = 3;
				return (T)Array.newInstance(clazz.getComponentType(), length);
			default :
				break;
		}
		return clazz.getDeclaredConstructor(getParameterTypes(initArgs)).newInstance(initArgs);
	}

	/**
	 * Get an {@link Class} object array of the given {@link Object} array
	 *
	 * @param parameterTypes
	 *            the parameter types
	 * @return the {@link Class} object array
	 */
	public static Class<?>[] getParameterTypes(Object... parameterTypes)
	{
		if (parameterTypes == null || parameterTypes.length == 0)
		{
			return new Class<?>[] { };
		}
		Class<?>[] parameterTypeClasses = new Class[parameterTypes.length];
		for (int i = 0; i < parameterTypes.length; i++)
		{
			parameterTypeClasses[i] = parameterTypes[i].getClass();
		}
		return parameterTypeClasses;
	}
}
