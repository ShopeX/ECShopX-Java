/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.kujiale.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 设计师方案列表成功信封（标准 ApiResult，front KuController.desginWorkList）。
 * 证据：{@code KujialeDesignerWorksH5ListService.getDesignerWorksList}——data 恒 2 键 total_count（Long）+ list（26 键行）。
 * 过滤：keywords → design_name LIKE；tags_params 数组逐元素 {tag_category_id,tag_id} 查 design_id **交集**
 * （交集空 → design_id='' 恒空结果；**非数组非空对象 → 422 参数无效**；{} 视为未传）；
 * city_id 标量 → city LIKE，数组 → 多 city LIKE OR（空白元素剔除，全空视为未传）；
 * sort：hot → view_count DESC / latest → ku_created DESC / 其他 → 无排序；
 * page<1 归一 1；pageSize 缺省/＜1 → **50（无上限截断）**。平台级作品表无 company 过滤。只读。
 */
@Schema(name = "KujialeFrontDesignListSuccessEnvelope")
public class KujialeFrontDesignListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（2 键）")
	public KujialeFrontDesignListDataDoc data;

	@Schema(name = "KujialeFrontDesignListData")
	public static class KujialeFrontDesignListDataDoc {

		@Schema(description = "总条数（Long）", example = "12")
		public Long total_count;

		@ArraySchema(arraySchema = @Schema(description = "方案行数组（26 键；无命中 → []）"),
				schema = @Schema(implementation = KujialeFrontDesignListRowDoc.class))
		public List<KujialeFrontDesignListRowDoc> list;
	}
}