package cn.shopex.ecshopx.orders.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.Test;

class OrderRemarkPresetTableContractTest {

	@Test
	void entityMapsToOrdersRemarkPresetsWithExpectedColumns() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfo info =
				TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), OrderRemarkPreset.class);

		assertThat(info.getTableName()).isEqualTo("orders_remark_presets");
		assertThat(info.getKeyColumn()).isEqualTo("id");
		List<String> columns = info.getFieldList().stream().map(TableFieldInfo::getColumn).toList();
		assertThat(columns)
				.containsExactlyInAnyOrder("company_id", "content", "sort", "created_at", "updated_at");
	}
}