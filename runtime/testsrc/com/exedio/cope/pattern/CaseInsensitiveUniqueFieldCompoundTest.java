/*
 * Copyright (C) 2004-2015  exedio GmbH (www.exedio.com)
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 2.1 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 */

package com.exedio.cope.pattern;

import static com.exedio.cope.pattern.CaseInsensitiveUniqueField.create;
import static com.exedio.cope.tojunit.Assert.assertFails;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.exedio.cope.Item;
import com.exedio.cope.Model;
import com.exedio.cope.StringField;
import com.exedio.cope.TestWithEnvironment;
import com.exedio.cope.UniqueViolationException;
import com.exedio.cope.instrument.WrapperType;
import java.util.List;
import org.junit.jupiter.api.Test;

public class CaseInsensitiveUniqueFieldCompoundTest extends TestWithEnvironment
{
	public CaseInsensitiveUniqueFieldCompoundTest()
	{
		super(model);
	}

	private static final Model model = new Model(MyItem.TYPE);

	@Test void test()
	{
		assertEquals(null, MyItem.field.getLowerCase().getImplicitUniqueConstraint());
		assertEquals(
				List.of(MyItem.field.getLowerCase(), MyItem.organization, MyItem.language),
				MyItem.field.getUniqueConstraint().getFields());

		final MyItem first = new MyItem("organization1", "en", "Alpha");
		final MyItem sameNameOtherOrganization = new MyItem("organization2", "en", "alpha");
		final MyItem sameNameOtherLanguage = new MyItem("organization1", "de", "ALPHA");

		assertEquals("Alpha", MyItem.field.get(first));
		assertEquals("alpha", MyItem.field.getLowerCase().get(first));
		assertEquals(first, MyItem.field.searchUnique(MyItem.class, "aLPHa", "organization1", "en"));
		assertEquals(first, MyItem.field.searchUniqueStrict(MyItem.class, "alpha", "organization1", "en"));
		assertEquals(first, MyItem.forField("aLPHa", "organization1", "en"));
		assertEquals(first, MyItem.forFieldStrict("alpha", "organization1", "en"));
		assertEquals(null, MyItem.forField("beta", "organization1", "en"));
		assertFails(() -> MyItem.forFieldStrict("beta", "organization1", "en"), IllegalArgumentException.class, "expected result of size one, but was empty for query: select this from MyItem where (field-lowerCase='beta' and organization='organization1' and language='en')");
		assertEquals("alpha", MyItem.field.get(sameNameOtherOrganization));
		assertEquals("ALPHA", MyItem.field.get(sameNameOtherLanguage));

		assertFails(
				() -> new MyItem("organization1", "en", "aLpHa"),
				UniqueViolationException.class,
				"unique violation for MyItem.field-unique",
				MyItem.field.getUniqueConstraint());
		assertFails(
				() -> sameNameOtherLanguage.setLanguage("en"),
				UniqueViolationException.class,
				"unique violation on " + sameNameOtherLanguage + " for MyItem.field-unique",
				MyItem.field.getUniqueConstraint(),
				sameNameOtherLanguage);
		assertEquals("de", MyItem.language.get(sameNameOtherLanguage));

		assertFails(
				() -> MyItem.field.searchUnique(MyItem.class, "alpha", "organization1", "en", "more"),
				IllegalArgumentException.class,
				"uniqueWithValues must be of length 2, but was [organization1, en, more] on MyItem.field");
		assertFails(
				() -> MyItem.field.searchUniqueStrict(MyItem.class, "alpha", "organization1", "en", "more"),
				IllegalArgumentException.class,
				"uniqueWithValues must be of length 2, but was [organization1, en, more] on MyItem.field");
		assertFails(
				() -> MyItem.field.searchUnique(MyItem.class, "alpha", "organization1"),
				IllegalArgumentException.class,
				"uniqueWithValues must be of length 2, but was [organization1] on MyItem.field");
		assertFails(
				() -> MyItem.field.searchUniqueStrict(MyItem.class, "alpha", "organization1"),
				IllegalArgumentException.class,
				"uniqueWithValues must be of length 2, but was [organization1] on MyItem.field");
		assertFails(
				() -> MyItem.field.searchUnique(MyItem.class, "alpha"),
				IllegalArgumentException.class,
				"uniqueWithValues must be of length 2, but was [] on MyItem.field");
		assertFails(
				() -> MyItem.field.searchUniqueStrict(MyItem.class, "alpha"),
				IllegalArgumentException.class,
				"uniqueWithValues must be of length 2, but was [] on MyItem.field");
		assertFails(
				() -> MyItem.field.searchUnique(MyItem.class, "alpha", (Object[])null),
				NullPointerException.class,
				"uniqueWithValues");
		assertFails(
				() -> MyItem.field.searchUniqueStrict(MyItem.class, "alpha", (Object[])null),
				NullPointerException.class,
				"uniqueWithValues");
		assertFails(
				() -> MyItem.field.searchUnique(MyItem.class, "alpha", new Object[]{null,null}),
				NullPointerException.class,
				"cannot search uniquely for null on MyItem.field-unique for MyItem.organization");
		assertFails(
				() -> MyItem.field.searchUniqueStrict(MyItem.class, "alpha", new Object[]{null,null}),
				NullPointerException.class,
				"cannot search uniquely for null on MyItem.field-unique for MyItem.organization");
	}

	@WrapperType(indent=2)
	static final class MyItem extends Item
	{
		static final StringField organization = new StringField();
		static final StringField language = new StringField();
		static final CaseInsensitiveUniqueField field = create(new StringField(), organization, language);

		/**
		 * Creates a new MyItem with all the fields initially needed.
		 * @param organization the initial value for field {@link #organization}.
		 * @param language the initial value for field {@link #language}.
		 * @param field the initial value for field {@link #field}.
		 * @throws com.exedio.cope.MandatoryViolationException if organization, language, field is null.
		 * @throws com.exedio.cope.StringCharSetViolationException if field violates its character set constraint.
		 * @throws com.exedio.cope.StringLengthViolationException if organization, language, field violates its length constraint.
		 * @throws com.exedio.cope.UniqueViolationException if organization, language, field is not unique.
		 */
		@com.exedio.cope.instrument.Generated // customize with @WrapperType(constructor=...) and @WrapperInitial
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedInnerClassAccess"})
		MyItem(
					@javax.annotation.Nonnull final java.lang.String organization,
					@javax.annotation.Nonnull final java.lang.String language,
					@javax.annotation.Nonnull final java.lang.String field)
				throws
					com.exedio.cope.MandatoryViolationException,
					com.exedio.cope.StringCharSetViolationException,
					com.exedio.cope.StringLengthViolationException,
					com.exedio.cope.UniqueViolationException
		{
			this(new com.exedio.cope.SetValue<?>[]{
				com.exedio.cope.SetValue.map(MyItem.organization,organization),
				com.exedio.cope.SetValue.map(MyItem.language,language),
				com.exedio.cope.SetValue.map(MyItem.field,field),
			});
		}

		/**
		 * Creates a new MyItem and sets the given fields initially.
		 */
		@com.exedio.cope.instrument.Generated // customize with @WrapperType(genericConstructor=...)
		private MyItem(final com.exedio.cope.SetValue<?>... setValues){super(setValues);}

		/**
		 * Returns the value of {@link #organization}.
		 */
		@com.exedio.cope.instrument.Generated // customize with @Wrapper(wrap="get")
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		@javax.annotation.Nonnull
		java.lang.String getOrganization()
		{
			return MyItem.organization.get(this);
		}

		/**
		 * Sets a new value for {@link #organization}.
		 */
		@com.exedio.cope.instrument.Generated // customize with @Wrapper(wrap="set")
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		void setOrganization(@javax.annotation.Nonnull final java.lang.String organization)
				throws
					com.exedio.cope.MandatoryViolationException,
					com.exedio.cope.UniqueViolationException,
					com.exedio.cope.StringLengthViolationException
		{
			MyItem.organization.set(this,organization);
		}

		/**
		 * Returns the value of {@link #language}.
		 */
		@com.exedio.cope.instrument.Generated // customize with @Wrapper(wrap="get")
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		@javax.annotation.Nonnull
		java.lang.String getLanguage()
		{
			return MyItem.language.get(this);
		}

		/**
		 * Sets a new value for {@link #language}.
		 */
		@com.exedio.cope.instrument.Generated // customize with @Wrapper(wrap="set")
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		void setLanguage(@javax.annotation.Nonnull final java.lang.String language)
				throws
					com.exedio.cope.MandatoryViolationException,
					com.exedio.cope.UniqueViolationException,
					com.exedio.cope.StringLengthViolationException
		{
			MyItem.language.set(this,language);
		}

		/**
		 * Returns the value of {@link #field}.
		 */
		@com.exedio.cope.instrument.Generated // customize with @Wrapper(wrap="get")
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		@javax.annotation.Nonnull
		java.lang.String getField()
		{
			return MyItem.field.get(this);
		}

		/**
		 * Sets a new value for {@link #field}.
		 */
		@com.exedio.cope.instrument.Generated // customize with @Wrapper(wrap="set")
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		void setField(@javax.annotation.Nonnull final java.lang.String field)
				throws
					com.exedio.cope.MandatoryViolationException,
					com.exedio.cope.StringLengthViolationException,
					com.exedio.cope.UniqueViolationException,
					com.exedio.cope.StringCharSetViolationException
		{
			MyItem.field.set(this,field);
		}

		/**
		 * Finds a myItem by its unique fields, ignoring case for {@link #field}.
		 * @param field shall be equal to field {@link #field}, ignoring case.
		 * @return null if there is no matching item.
		 */
		@com.exedio.cope.instrument.Generated // customize with @Wrapper(wrap="for")
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		@javax.annotation.Nullable
		static MyItem forField(@javax.annotation.Nonnull final java.lang.String field,@javax.annotation.Nonnull final java.lang.String organization,@javax.annotation.Nonnull final java.lang.String language)
		{
			return MyItem.field.searchUnique(MyItem.class,field,organization,language);
		}

		/**
		 * Finds a myItem by its unique fields, ignoring case for {@link #field}.
		 * @param field shall be equal to field {@link #field}, ignoring case.
		 * @throws java.lang.IllegalArgumentException if there is no matching item.
		 */
		@com.exedio.cope.instrument.Generated // customize with @Wrapper(wrap="forStrict")
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		@javax.annotation.Nonnull
		static MyItem forFieldStrict(@javax.annotation.Nonnull final java.lang.String field,@javax.annotation.Nonnull final java.lang.String organization,@javax.annotation.Nonnull final java.lang.String language)
				throws
					java.lang.IllegalArgumentException
		{
			return MyItem.field.searchUniqueStrict(MyItem.class,field,organization,language);
		}

		@com.exedio.cope.instrument.Generated
		@java.io.Serial
		private static final long serialVersionUID = 1l;

		/**
		 * The persistent type information for myItem.
		 */
		@com.exedio.cope.instrument.Generated // customize with @WrapperType(type=...)
		static final com.exedio.cope.Type<MyItem> TYPE = com.exedio.cope.TypesBound.newType(MyItem.class,MyItem::new);

		/**
		 * Activation constructor. Used for internal purposes only.
		 * @see com.exedio.cope.Item#Item(com.exedio.cope.ActivationParameters)
		 */
		@com.exedio.cope.instrument.Generated
		private MyItem(final com.exedio.cope.ActivationParameters ap){super(ap);}
	}
}
