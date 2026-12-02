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

package cn.shopex.ecshopx.kujiale.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取设计师作品列表成功响应（KuController.getDesignerWorksList）。
 * **外层裸 {data:…}，无 ApiResult code/msg 包装**（Map.of("data", inner)）；
 * inner 固定 5 键 success/total_count/page/pageSize/list（KujialeDesignerWorksListService.buildSuccessBody）。
 * keyword 非空（未 trim）优先：design_name/design_id LIKE %keyword%（忽略 design_name/design_id 参数）；
 * 否则 design_name 模糊 + design_id 精确；created DESC；SQL 无 company_id 过滤（平台级作品表）。只读。
 */
@Schema(name = "KujialeWorksListSuccessEnvelope", description = "成功响应（裸 {data:…}，无 code/msg 包装）")
public class KujialeWorksListSuccessEnvelopeDoc {

	@Schema(description = "列表数据")
	public KujialeWorksListDataDoc data;

	@Schema(name = "KujialeWorksListData")
	public static class KujialeWorksListDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean success;

		@Schema(description = "符合条件的作品总数（keyword 分支 COUNT(*)，否则 COUNT(id)）", example = "1")
		public Long total_count;

		@Schema(description = "当前页码（回显解析值，缺省 1）", example = "1")
		public Integer page;

		@Schema(description = "每页条数（回显解析值，缺省 20，上限 100）", example = "20")
		public Integer pageSize;

		@Schema(description = "作品行（created DESC；无记录时空数组）")
		public List<KujialeWorksListRowDoc> list;
	}
}