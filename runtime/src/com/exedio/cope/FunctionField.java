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

package com.exedio.cope;

import static java.util.Objects.requireNonNull;

import com.exedio.cope.instrument.Parameter;
import com.exedio.cope.instrument.Wrap;
import com.exedio.cope.misc.Arrays;
import com.exedio.cope.misc.PrimitiveUtil;
import com.exedio.cope.misc.instrument.FinalSettableGetter;
import com.exedio.cope.misc.instrument.NullableIfOptional;
import java.io.Serial;
import java.lang.reflect.AnnotatedElement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public abstract class FunctionField<E extends @Nullable Object> extends Field<E>
	implements Function<E>, Copyable
{
	@Serial
	private static final long serialVersionUID = 1l;

	final boolean unique;
	private final @Nullable UniqueConstraint implicitUniqueConstraint;
	final CopyFrom @Nullable [] copyFrom;
	private final CopyConstraint @Nullable [] implicitCopyConstraintsFrom;
	final @Nullable DefaultSupplier<E> defaultS;
	private @Nullable ArrayList<UniqueConstraint> uniqueConstraints;
	private boolean isRedundantByCopyConstraint;

	@SuppressWarnings("AssignmentToCollectionOrArrayFieldFromParameter")
	FunctionField(
			final boolean isfinal,
			final boolean optional,
			final ValueClass<E> valueClass,
			final boolean unique,
			final CopyFrom @Nullable [] copyFrom,
			final @Nullable DefaultSupplier<E> defaultS)
	{
		super(isfinal, optional, valueClass);
		this.unique = unique;
		this.copyFrom = copyFrom;
		//noinspection ThisEscapedInObjectConstruction
		this.implicitUniqueConstraint = unique ? new UniqueConstraint(this) : null;
		this.implicitCopyConstraintsFrom = (copyFrom!=null) ? newCopyConstraintsFrom(copyFrom) : null;

		this.defaultS = defaultS!=null ? defaultS.forNewField() : null;
	}

	private CopyConstraint[] newCopyConstraintsFrom(final CopyFrom[] copyFrom)
	{
		assert copyFrom.length>0;
		final CopyConstraint[] result = new CopyConstraint[copyFrom.length];
		for(int i = 0; i<copyFrom.length; i++)
			result[i] = new CopyConstraint(copyFrom[i].target, this, copyFrom[i].template, copyFrom[i].origin(this), false);
		return result;
	}

	final void mountDefault()
	{
		if(defaultS!=null)
			defaultS.mount(this);
	}

	public final boolean hasDefault()
	{
		return defaultS!=null;
	}

	public final E getDefaultConstant()
	{
		return (defaultS instanceof DefaultConstant) ? ((DefaultConstant<@NonNull E>)defaultS).value : null;
	}

	final @Nullable DefaultConstant<@NonNull E> defaultConstant(final E value)
	{
		return value!=null ? new DefaultConstant<>(value, null) : null;
	}

	final DefaultConstant<@NonNull E> defaultConstantSuspicious(final E value, final String suspicion)
	{
		return new DefaultConstant<@NonNull E>(requireNonNull(value), requireNonNull(suspicion));
	}

	private static final class DefaultConstant<E> extends DefaultSupplier<E>
	{
		final E value;
		final @Nullable String suspicion;

		DefaultConstant(final E value, final @Nullable String suspicion)
		{
			this.value = value;
			this.suspicion = suspicion;

			//noinspection ConstantValue OK: redundant check
			assert value!=null;
		}

		@Override
		E generate(final Context ctx)
		{
			return value;
		}

		@Override
		DefaultSupplier<E> forNewField()
		{
			return this;
		}

		@Override
		void mount(final FunctionField<E> field)
		{
			try
			{
				field.check(value, null);
			}
			catch(final ConstraintViolationException e)
			{
				// BEWARE
				// Must not make exception available to public,
				// since it contains a reference to this function field,
				// which has not been constructed successfully.
				throw new IllegalArgumentException(
						"The default constant '" + value + "' of the field " +
						"does not comply to one of it's own constraints, " +
						"caused a " + e.getClass().getSimpleName() +
						": " + e.getMessageWithoutFeature());
			}
		}
	}

	@Override
	public final Collection<String> getSuspicions()
	{
		final Collection<String> superResult = super.getSuspicions();
		final String suspicion = defaultS instanceof final DefaultConstant<?> dc ? dc.suspicion : null;
		if(suspicion==null)
			return superResult;
		final ArrayList<String> result = new ArrayList<>(superResult);
		result.add(suspicion);
		return Collections.unmodifiableList(result);
	}

	/**
	 * Returns true, if a value for the field should be specified
	 * on the creation of an item.
	 * This implementation returns
	 * <code>({@link #isFinal() isFinal()} || {@link #isMandatory() isMandatory()}) &amp;&amp; !{@link #hasDefault()}</code>.
	 */
	@Override
	public final boolean isInitial()
	{
		return !hasDefault() && !isRedundantByCopyConstraint && super.isInitial();
	}

	protected final CopyFrom[] addCopyFrom(final CopyFrom copyFrom)
	{
		requireNonNull(copyFrom);
		if(this.copyFrom==null)
			return new CopyFrom[]{copyFrom};

		return Arrays.append(this.copyFrom, copyFrom);
	}

	protected static final class CopyFrom
	{
		final ItemField<?> target;
		final Supplier<? extends FunctionField<?>> template;

		CopyFrom(final ItemField<?> target, final Supplier<? extends FunctionField<?>> template)
		{
			this.target = requireNonNull(target, "target");
			this.template = requireNonNull(template, "template");
		}

		java.util.function.Function<String,String> origin(final FunctionField<?> copy)
		{
			return template -> copy + ".copyFrom(" + target.getName() + ',' + template + ')';
		}
	}

	@Override
	void mount(final Type<?> type, final String name, final AnnotatedElement annotationSource)
	{
		super.mount(type, name, annotationSource);

		if(implicitUniqueConstraint!=null)
			implicitUniqueConstraint.mount(type, name + UniqueConstraint.IMPLICIT_UNIQUE_SUFFIX, null);
		if(implicitCopyConstraintsFrom!=null)
			for(final CopyConstraint constraint : implicitCopyConstraintsFrom)
				constraint.mount(type, name + "CopyFrom" + constraint.getTarget().getName(), null);
		if(defaultS!=null)
			defaultS.mount(type, name, annotationSource);
	}

	final void checkValueClass(final Class<?> superClass)
	{
		if(!superClass.isAssignableFrom(valueClass.get()))
			throw new RuntimeException("is not a subclass of " + superClass.getName() + ": "+valueClass.getName());
	}

	// just to make sure the result is a FunctionField
	@Override public abstract FunctionField<E> toFinal();
	@Override public abstract FunctionField<@Nullable E> optional();

	public abstract FunctionField<E> copy();

	@Override
	public final FunctionField<E> copy(final CopyMapper mapper)
	{
		return mapper.copy(this);
	}

	/**
	 * Returns a new FunctionField,
	 * that differs from this FunctionField
	 * by being unique.
	 * If this FunctionField is already unique,
	 * the result is equal to this FunctionField.
	 * @see #getImplicitUniqueConstraint()
	 */
	@SuppressWarnings("unused") // OK: Methods are tested on implementation classes, but never used as a member of this interface.
	public abstract FunctionField<E> unique();

	public abstract FunctionField<E> nonUnique();

	/**
	 * To be deprecated, use {@link #copyFrom(ItemField, Supplier)} instead.
	 * @see ItemField#copyTo(FunctionField)
	 */
	public abstract FunctionField<E> copyFrom(ItemField<?> target);

	/**
	 * @see #copyFromSelf(ItemField)
	 * @see ItemField#copyTo(FunctionField,Supplier)
	 */
	public abstract FunctionField<E> copyFrom(ItemField<?> target, Supplier<? extends FunctionField<E>> template);

	/**
	 * Shortcut for {@link #copyFrom(ItemField, Supplier) copyFrom(target, template)}
	 * when copy and template are identical.
	 * That means
	 * <pre>
	 * static final StringField myField = new StringField().copyFrom(myTarget, () -&gt; MyItem.myField);
	 * </pre>
	 * can und must be rewritten as
	 * <pre>
	 * static final StringField myField = new StringField().copyFromSelf(myTarget);
	 * </pre>
	 * @see #copyFrom(ItemField, Supplier)
	 * @see ItemField#copyToSelf(FunctionField)
	 */
	public abstract FunctionField<E> copyFromSelf(ItemField<?> target);

	/**
	 * Returns a new FunctionField that differs from this FunctionField
	 * by having no {@link #copyFrom(ItemField,Supplier) copyFrom} fields set.
	 */
	public abstract FunctionField<E> noCopyFrom();

	/**
	 * Equivalent to {@link #defaultTo(Object) defaultTo(null)}.
	 */
	public abstract FunctionField<E> noDefault();

	/**
	 * @param defaultConstant
	 * May be null, then the call is equivalent to {@link #noDefault()}.
	 */
	public abstract FunctionField<E> defaultTo(E defaultConstant);

	boolean overlaps(final FunctionField<?> other)
	{
		return getClass().equals(other.getClass());
	}

	abstract E get(final Row row);
	abstract void set(final Row row, final E surface);

	final void setAndCast(final Row row, final Object surface)
	{
		set(row, valueClass.cast(surface));
	}

	@Override
	public final void requireSupportForGet()
	{
		// always supported
	}

	@Wrap(order=10, doc=Wrap.GET_DOC, hide=PrimitiveGetter.class, nullability=NullableIfOptional.class)
	@Override
	public final E get(final Item item)
	{
		item.type.assertBelongs(this);

		return valueClass.cast(item.getEntity().get(this));
	}

	final @NonNull E getMandatoryObject(final Item item)
	{
		if(optional)
			throw new IllegalArgumentException("field " + this + " is not mandatory");

		final E result = get(item);
		if(result==null)
			throw new NullPointerException("field " + this + " returns null in getMandatory");
		return result;
	}

	@Override
	public final E get(final FieldValues item)
	{
		return item.get(this);
	}

	@Wrap(order=20,
			doc=Wrap.SET_DOC,
			hide={FinalSettableGetter.class, RedundantByCopyConstraintGetter.class, PrimitiveGetter.class},
			thrownGetter=InitialThrown.class)
	@Override
	public final void set(final Item item, @Parameter(nullability=NullableIfOptional.class) final E value)
	{
		item.set(this, value);
	}

	/**
	 * @deprecated For internal use within COPE only.
	 */
	@Override
	@Deprecated // OK: for internal use within COPE only
	public final void check(@SuppressWarnings("ClassEscapesDefinedScope") final TC tc, final Join join)
	{
		tc.check(this, join);
	}

	/**
	 * @deprecated For internal use within COPE only.
	 */
	@Override
	@Deprecated // OK: for internal use within COPE only
	public void append(@SuppressWarnings("ClassEscapesDefinedScope") final Statement st, final Join join)
	{
		st.append(column(), join);
	}

	/**
	 * Returns the unique constraint of this field,
	 * that has been created implicitly when creating this field.
	 * Does return null, if there is no such unique constraint.
	 * @see #getUniqueConstraints()
	 * @see #unique()
	 */
	public @Nullable UniqueConstraint getImplicitUniqueConstraint()
	{
		return implicitUniqueConstraint;
	}

	/**
	 * Returns a list of unique constraints this field is part of.
	 * This includes an
	 * {@link #getImplicitUniqueConstraint() implicit unique constraint},
	 * if there is one for this field.
	 */
	public List<UniqueConstraint> getUniqueConstraints()
	{
		return uniqueConstraints!=null ? Collections.unmodifiableList(uniqueConstraints) : List.of();
	}

	@Override
	public Function<E> bind(final Join join)
	{
		return new BindFunction<>(this, join);
	}

	@Override
	public Set<Class<? extends Throwable>> getInitialExceptions()
	{
		final Set<Class<? extends Throwable>> result = super.getInitialExceptions();
		if(uniqueConstraints!=null)
			result.add(UniqueViolationException.class);
		return result;
	}

	final void registerUniqueConstraint(final UniqueConstraint constraint)
	{
		//noinspection ConstantValue OK: redundant check
		if(constraint==null)
			throw new NullPointerException();

		if(uniqueConstraints==null)
		{
			uniqueConstraints = new ArrayList<>();
		}
		else
		{
			if(uniqueConstraints.contains(constraint))
				throw new RuntimeException(constraint.toString());
		}

		uniqueConstraints.add(constraint);
	}

	final void setRedundantByCopyConstraint()
	{
		isRedundantByCopyConstraint = true;
	}

	public final boolean isRedundantByCopyConstraint()
	{
		return isRedundantByCopyConstraint;
	}

	/**
	 * Finds an item by its unique fields.
	 * @return null if there is no matching item.
	 * @throws NullPointerException if value is null.
	 */
	public final @Nullable Item searchUnique(final E value)
	{
		if(value==null)
			throw new NullPointerException("cannot search uniquely for null on " + getID());
		// TODO: search nativly for unique constraints
		return getType().searchSingleton(is(value));
	}

	/**
	 * Finds an item by its unique fields.
	 * @return null if there is no matching item.
	 * @throws NullPointerException if value is null.
	 */
	@Wrap(order=100, name=Wrap.FOR_NAME,
			doc=Wrap.FOR_DOC,
			docReturn=Wrap.FOR_RETURN,
			hide={NonUniqueGetter.class, PrimitiveGetter.class})
	@Nullable
	public final <P extends Item> P searchUnique(
			final Class<P> typeClass,
			@Parameter(doc=Wrap.FOR_PARAM) final E value)
	{
		final Type<P> type =
				requireParentClass(typeClass, "typeClass");
		requireNonNull(value, () -> "cannot search uniquely for null on " + getID());

		if(implicitUniqueConstraint!=null)
		{
			final Item cacheResult = implicitUniqueConstraint.searchCached(value);
			if(cacheResult!=null)
				return type.cast(cacheResult);
		}

		return type.searchSingleton(is(value));
	}

	/**
	 * Finds an item by its unique fields.
	 * @throws NullPointerException if value is null.
	 * @throws IllegalArgumentException if there is no matching item.
	 */
	@Wrap(order=110, name=Wrap.FOR_STRICT_NAME,
			doc=Wrap.FOR_DOC,
			hide={NonUniqueGetter.class, PrimitiveGetter.class},
			thrown=@Wrap.Thrown(value=IllegalArgumentException.class, doc=Wrap.FOR_STRICT_THROWN))
	public final <P extends Item> P searchUniqueStrict(
			final Class<P> typeClass,
			@Parameter(doc=Wrap.FOR_PARAM) final E value)
		throws IllegalArgumentException
	{
		final Type<P> type =
				requireParentClass(typeClass, "typeClass");
		requireNonNull(value, () -> "cannot search uniquely for null on " + getID());

		if(implicitUniqueConstraint!=null)
		{
			final Item cacheResult = implicitUniqueConstraint.searchCached(value);
			if(cacheResult!=null)
				return type.cast(cacheResult);
		}

		return type.searchSingletonStrict(is(value));
	}

	boolean isPrimitive()
	{
		return isMandatory() && (PrimitiveUtil.toPrimitive(getValueClass())!=null);
	}
}
