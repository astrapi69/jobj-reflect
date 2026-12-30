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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.github.astrapi69.modjenesis.ObjenesisException;

/**
 * What {@link InstanceFactory} does with a class none of whose constructors it can call
 */
class WithoutAConstructorTest
{

	/** Has no constructor without arguments, and the one it has refuses to run */
	static class NeverConstructed
	{

		private final String name;

		private int count = 42;

		NeverConstructed(final Integer number)
		{
			throw new IllegalStateException("the constructor was called with " + number);
		}
	}

	@Test
	@DisplayName("the object is made without a constructor, so its fields hold their default values")
	void theFieldsHoldTheirDefaultValues()
	{
		NeverConstructed made = InstanceFactory.newInstanceWithModjenesis(NeverConstructed.class);

		assertNull(made.name);
		assertEquals(0, made.count);
	}

	@Test
	@DisplayName("a class without a constructor for no arguments gets an object all the same")
	void theSecondWay()
	{
		assertInstanceOf(NeverConstructed.class,
			InstanceFactory.newInstance(NeverConstructed.class));
		assertInstanceOf(NeverConstructed.class,
			InstanceFactory.newOptionalInstance(NeverConstructed.class).orElseThrow());
	}

	@Test
	@DisplayName("arguments no constructor takes are refused, not dropped")
	void argumentsNoConstructorTakes()
	{
		assertThrows(ObjenesisException.class,
			() -> InstanceFactory.newInstanceWithModjenesis(NeverConstructed.class, "name"));
		assertThrows(ObjenesisException.class,
			() -> InstanceFactory.newOptionalInstance(NeverConstructed.class, "name"));
		assertThrows(ObjenesisException.class,
			() -> InstanceFactory.newInstance(NeverConstructed.class, "name"));
	}
}
