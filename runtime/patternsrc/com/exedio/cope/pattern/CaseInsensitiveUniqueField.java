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

import static com.exedio.cope.misc.Conditions.unisonNull;
import static java.util.Objects.requireNonNull;

import com.exedio.cope.CheckConstraint;
import com.exedio.cope.Condition;
import com.exedio.cope.FunctionField;
import com.exedio.cope.Item;
import com.exedio.cope.MandatoryViolationException;
import com.exedio.cope.MysqlExtendedVarchar;
import com.exedio.cope.Pattern;
import com.exedio.cope.SetValue;
import com.exedio.cope.Settable;
import com.exedio.cope.StringField;
import com.exedio.cope.UniqueConstraint;
import com.exedio.cope.instrument.Parameter;
import com.exedio.cope.instrument.Wrap;
import com.exedio.cope.instrument.WrapFeature;
import com.exedio.cope.misc.CopeSchemaNameElement;
import com.exedio.cope.misc.instrument.FinalSettableGetter;
import com.exedio.cope.misc.instrument.InitialExceptionsSettableGetter;
import com.exedio.cope.misc.instrument.NullableIfOptional;
import com.exedio.cope.util.CharSet;
import java.io.Serial;
import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.NullUnmarked;
import org.jspecify.annotations.Nullable;

@NullMarked // TODO annotated @NullUnmarked where nullability depends on mandatory/optional, lacking a generic variable
@WrapFeature
public final class CaseInsensitiveUniqueField extends Pattern implements Settable<String>
{
	/**
	 * Creates a case-insensitive unique field that is unique together with the given fields.
	 * The case-insensitive field is the first field in the unique constraint, followed by
	 * {@code uniqueWith} in the given order.
	 */
	public static CaseInsensitiveUniqueField create(
			final StringField pristine,
			final FunctionField<?>... uniqueWith)
	{
		return new CaseInsensitiveUniqueField(pristine, uniqueWith);
	}

	private final StringField pristine, lowerCase;
	private final @Nullable CheckConstraint unisonNull;
	private final CheckConstraint unisonCase;
	private final UniqueConstraint uniqueConstraint;

	private CaseInsensitiveUniqueField(final StringField pristine, final FunctionField<?>[] uniqueWith)
	{
		requireNonNull(pristine, "pristine");
		requireNonNull(uniqueWith, "uniqueWith");
		for(final FunctionField<?> field : uniqueWith)
			requireNonNull(field, "uniqueWith field");

		if(pristine.getImplicitUniqueConstraint()!=null)
			throw new IllegalArgumentException("pristine must not be unique");

		this.pristine = addSourceFeature(pristine, "pristine", CustomAnnotatedElement.create(CopeSchemaNameElement.getEmpty()));
		final CharSet charSet = pristine.getCharSet();
		StringField lowerCase = pristine.charSet(
				charSet==null
				? new CharSet('\u0000', (char)('A'-1), (char)('Z'+1), '\uFFFF')
				: charSet.remove('A', 'Z'));
		if(uniqueWith.length==0)
			lowerCase = lowerCase.unique();
		//noinspection AnonymousInnerClassMayBeStatic
		this.lowerCase = addSourceFeature(lowerCase,
				"lowerCase",
				CustomAnnotatedElement.create(new MysqlExtendedVarchar() { @Override public Class<? extends Annotation> annotationType() { return MysqlExtendedVarchar.class; } }));
		this.unisonNull =
				pristine.isMandatory()
				? null
				: addSourceFeature(new CheckConstraint(unisonNull(List.of(this.pristine, this.lowerCase))), "unisonNull");
		this.unisonCase = addSourceFeature(new CheckConstraint(this.pristine.toLowerCase().is(this.lowerCase)), "unisonCase");
		if(uniqueWith.length==0)
		{
			this.uniqueConstraint = requireNonNull(this.lowerCase.getImplicitUniqueConstraint());
		}
		else
		{
			final FunctionField<?>[] fields = new FunctionField<?>[uniqueWith.length + 1];
			fields[0] = this.lowerCase;
			System.arraycopy(uniqueWith, 0, fields, 1, uniqueWith.length);
			this.uniqueConstraint = addSourceFeature(UniqueConstraint.create(fields), "unique");
		}
	}

	public StringField getPristine()
	{
		return pristine;
	}

	public StringField getLowerCase()
	{
		return lowerCase;
	}

	public @Nullable CheckConstraint getUnisonNull()
	{
		return unisonNull;
	}

	public CheckConstraint getUnisonCase()
	{
		return unisonCase;
	}

	/**
	 * Returns the unique constraint on the lower-case field and, if supplied to {@link #create(StringField, FunctionField...)},
	 * the additional fields.
	 */
	public UniqueConstraint getUniqueConstraint()
	{
		return uniqueConstraint;
	}

	@NullUnmarked
	@Override
	public SetValue<?>[] execute(final String value, final Item exceptionItem)
	{
		if(pristine.isMandatory())
			MandatoryViolationException.requireNonNull(value, this, exceptionItem);

		return new SetValue<?>[] {
				SetValue.map(pristine, value),
				SetValue.map(lowerCase, toLowerCase(value))
		};
	}

	@Override
	public boolean isFinal()
	{
		return pristine.isFinal();
	}

	@Override
	public boolean isMandatory()
	{
		return pristine.isMandatory();
	}

	@Override
	public Class<?> getInitialType()
	{
		return String.class;
	}

	@Override
	public boolean isInitial()
	{
		return pristine.isInitial();
	}

	@Override
	public Set<Class<? extends Throwable>> getInitialExceptions()
	{
		final Set<Class<? extends Throwable>> exceptions = pristine.getInitialExceptions();
		exceptions.addAll(lowerCase.getInitialExceptions());
		return exceptions;
	}

	@NullUnmarked
	@Wrap(order=10, doc=Wrap.GET_DOC, nullability=NullableIfOptional.class)
	public String get(@NonNull final Item item)
	{
		return pristine.get(item);
	}

	@NullUnmarked
	@Wrap(order=20,
			doc=Wrap.SET_DOC,
			thrownGetter=InitialExceptionsSettableGetter.class,
			hide=FinalSettableGetter.class)
	public void set(@NonNull final Item item, @Parameter(nullability=NullableIfOptional.class) final String value)
	{
		item.set(SetValue.map(this, value));
	}

	/**
	 * Finds an item by its unique fields.
	 * Additional values must be given in the same order as the additional fields
	 * supplied to {@link #create(StringField, FunctionField...)}.
	 * @return null if there is no matching item.
	 * @throws NullPointerException if value is null.
	 * @throws IllegalArgumentException if the number of additional values does not match.
	 */
	@Wrap(order=30, name=Wrap.FOR_NAME, varargsFeatures=CaseInsensitiveUniqueFieldFeaturesGetter.class,
			doc="Finds a {2} by its unique fields, ignoring case for {0}.",
			docReturn=Wrap.FOR_RETURN)
	@Nullable
	public <P extends Item> P searchUnique(
			final Class<P> typeClass,
			@Parameter(doc="shall be equal to field {0}, ignoring case.") final String value,
			final Object... uniqueWithValues)
	{
		if(lowerCase.getImplicitUniqueConstraint()==null)
			return uniqueConstraint.search(typeClass, buildUniqueSearchValues(value, uniqueWithValues));

		if(uniqueWithValues.length!=0)
			throw new IllegalArgumentException("uniqueWithValues must be empty on " + this);

		// separate branch for unique constraint with just one field allows taking advantage of UniqueCache
		return lowerCase.searchUnique(typeClass, toLowerCase(value));
	}

	/**
	 * Finds an item by its unique fields.
	 * Additional values must be given in the same order as the additional fields
	 * supplied to {@link #create(StringField, FunctionField...)}.
	 * @throws NullPointerException if value is null.
	 * @throws IllegalArgumentException if there is no matching item or the number of additional values does not match.
	 */
	@Wrap(order=40, name=Wrap.FOR_STRICT_NAME, varargsFeatures=CaseInsensitiveUniqueFieldFeaturesGetter.class,
			doc="Finds a {2} by its unique fields, ignoring case for {0}.",
			thrown=@Wrap.Thrown(value=IllegalArgumentException.class, doc=Wrap.FOR_STRICT_THROWN))
	public <P extends Item> P searchUniqueStrict(
			final Class<P> typeClass,
			@Parameter(doc="shall be equal to field {0}, ignoring case.") final String value,
			final Object... uniqueWithValues)
			throws IllegalArgumentException
	{
		if(lowerCase.getImplicitUniqueConstraint()==null)
			return uniqueConstraint.searchStrict(typeClass, buildUniqueSearchValues(value, uniqueWithValues));

		if(uniqueWithValues.length!=0)
			throw new IllegalArgumentException("uniqueWithValues must be empty on " + this);

		// separate branch for unique constraint with just one field allows taking advantage of UniqueCache
		return lowerCase.searchUniqueStrict(typeClass, toLowerCase(value));
	}

	@NullUnmarked public Condition isCaseSensitive(final String value) { return pristine .is(            value ); }
	@NullUnmarked public Condition isIgnoreCase   (final String value) { return lowerCase.is(toLowerCase(value)); }

	@NullUnmarked public Condition startsWithCaseSensitive(final String value) { return pristine .startsWith(            value ); }
	@NullUnmarked public Condition startsWithIgnoreCase   (final String value) { return lowerCase.startsWith(toLowerCase(value)); }

	@NullUnmarked public Condition endsWithCaseSensitive(final String value) { return pristine .endsWith(            value ); }
	@NullUnmarked public Condition endsWithIgnoreCase   (final String value) { return lowerCase.endsWith(toLowerCase(value)); }

	@NullUnmarked public Condition containsCaseSensitive(final String value) { return pristine .contains(            value ); }
	@NullUnmarked public Condition containsIgnoreCase   (final String value) { return lowerCase.contains(toLowerCase(value)); }


	private static @Nullable String toLowerCase(final @Nullable String value)
	{
		return value!=null ? value.toLowerCase(Locale.ROOT) : null;
	}

	private Object[] buildUniqueSearchValues(final String value, final Object[] uniqueWithValues)
	{
		requireNonNull(uniqueWithValues, "uniqueWithValues");
		final int fieldsSize = uniqueConstraint.getFields().size();
		if(uniqueWithValues.length!=fieldsSize-1)
			throw new IllegalArgumentException(
					"uniqueWithValues must be of length " + (fieldsSize-1) + ", " +
					"but was " + java.util.Arrays.toString(uniqueWithValues) + " on " + this);

		final Object[] result = new Object[fieldsSize];
		result[0] = toLowerCase(value);
		System.arraycopy(uniqueWithValues, 0, result, 1, uniqueWithValues.length);
		return result;
	}

	@Serial
	private static final long serialVersionUID = 1L;
}
