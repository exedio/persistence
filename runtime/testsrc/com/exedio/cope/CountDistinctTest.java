package com.exedio.cope;

import static com.exedio.cope.tojunit.Assert.assertContains;
import static com.exedio.cope.tojunit.Assert.assertFails;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.exedio.cope.instrument.WrapperType;
import com.exedio.dsmf.SQLRuntimeException;
import java.util.List;
import org.junit.jupiter.api.Test;

class CountDistinctTest extends TestWithEnvironment
{
	static final Model MODEL = new Model(ParentItem.TYPE, SimpleItem.TYPE);

	protected CountDistinctTest()
	{
		super(MODEL);
	}

	@Test
	void distinct()
	{
		new SimpleItem(3);
		new SimpleItem(3);
		new SimpleItem(5);
		assertContains(
				3, 5,
				new Query<>(SimpleItem.value.distinct()).search()
		);
		assertContains(
				2,
				new Query<>(SimpleItem.value.distinct().count()).search()
		);
	}

	@Test
	void grouped()
	{
		new SimpleItem(3).setGroup("a");
		new SimpleItem(3).setGroup("a");
		new SimpleItem(5).setGroup("b");
		new SimpleItem(7).setGroup("b");
		final Query<List<Object>> query = Query.newQuery(new Selectable<?>[]{SimpleItem.group, SimpleItem.value.distinct().count()}, SimpleItem.TYPE, null);
		query.setGroupBy(SimpleItem.group);
		assertContains(
				List.of("a", 1), List.of("b", 2),
				query.search()
		);
	}

	@Test
	void parentCount()
	{
		new SimpleItem().setParentField(3);
		new SimpleItem().setParentField(3);
		assertEquals(List.of(2), new Query<>(ParentItem.parentField.count()).search());
		assumeTrue(mysql||hsqldb); // temporary only, don't bother for other
		assertFails( // TODO should not fail
				() -> new Query<>(ParentItem.parentField.count(), SimpleItem.TYPE, Condition.ofTrue()).search(),
				SQLRuntimeException.class,
				mysql ? "SELECT COUNT(`ParentItem`.`parentField`) FROM `SimpleItem`"
						 : "SELECT COUNT(\"ParentItem\".\"parentField\") FROM \"SimpleItem\""
		);
	}

	@Test
	void parentMin()
	{
		new SimpleItem().setParentField(1);
		new SimpleItem().setParentField(2);
		assertEquals(List.of(1), new Query<>(ParentItem.parentField.min()).search());
		assertEquals(List.of(1), new Query<>(ParentItem.parentField.min(), SimpleItem.TYPE, Condition.ofTrue()).search());
	}

	@Test
	void parentDistinct()
	{
		new SimpleItem().setParentField(1);
		new SimpleItem().setParentField(1);
		new SimpleItem().setParentField(2);
		assertContains(1, 2, new Query<>(ParentItem.parentField.distinct()).search());
		assertContains(1, 2, new Query<>(ParentItem.parentField.distinct(), SimpleItem.TYPE, Condition.ofTrue()).search());
	}

	@WrapperType(comments=false, indent=2)
	abstract static class ParentItem extends Item
	{
		static final IntegerField parentField = new IntegerField().optional();

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedInnerClassAccess"})
		ParentItem()
		{
			this(com.exedio.cope.SetValue.EMPTY_ARRAY);
		}

		@com.exedio.cope.instrument.Generated
		protected ParentItem(final com.exedio.cope.SetValue<?>... setValues){super(setValues);}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		@javax.annotation.Nullable
		final java.lang.Integer getParentField()
		{
			return ParentItem.parentField.get(this);
		}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		final void setParentField(@javax.annotation.Nullable final java.lang.Integer parentField)
		{
			ParentItem.parentField.set(this,parentField);
		}

		@com.exedio.cope.instrument.Generated
		@java.io.Serial
		private static final long serialVersionUID = 2l;

		@com.exedio.cope.instrument.Generated
		static final com.exedio.cope.Type<ParentItem> TYPE = com.exedio.cope.TypesBound.newTypeAbstract(ParentItem.class);

		@com.exedio.cope.instrument.Generated
		protected ParentItem(final com.exedio.cope.ActivationParameters ap){super(ap);}
	}

	@WrapperType(comments=false, indent=2)
	static final class SimpleItem extends ParentItem
	{
		static final IntegerField value = new IntegerField().optional().toFinal();

		static final StringField group = new StringField().optional();

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedInnerClassAccess"})
		SimpleItem(
					@javax.annotation.Nullable final java.lang.Integer value)
		{
			this(new com.exedio.cope.SetValue<?>[]{
				com.exedio.cope.SetValue.map(SimpleItem.value,value),
			});
		}

		@com.exedio.cope.instrument.Generated
		private SimpleItem(final com.exedio.cope.SetValue<?>... setValues){super(setValues);}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		@javax.annotation.Nullable
		java.lang.Integer getValue()
		{
			return SimpleItem.value.get(this);
		}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		@javax.annotation.Nullable
		java.lang.String getGroup()
		{
			return SimpleItem.group.get(this);
		}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		void setGroup(@javax.annotation.Nullable final java.lang.String group)
				throws
					com.exedio.cope.StringLengthViolationException
		{
			SimpleItem.group.set(this,group);
		}

		@com.exedio.cope.instrument.Generated
		@java.io.Serial
		private static final long serialVersionUID = 1l;

		@com.exedio.cope.instrument.Generated
		static final com.exedio.cope.Type<SimpleItem> TYPE = com.exedio.cope.TypesBound.newType(SimpleItem.class,SimpleItem::new);

		@com.exedio.cope.instrument.Generated
		private SimpleItem(final com.exedio.cope.ActivationParameters ap){super(ap);}
	}
}
