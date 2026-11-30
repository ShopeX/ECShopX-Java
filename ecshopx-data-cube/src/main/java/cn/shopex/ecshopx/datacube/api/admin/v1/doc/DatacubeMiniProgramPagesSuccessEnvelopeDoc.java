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

package cn.shopex.ecshopx.datacube.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；小程序页面及参数信息成功信封（**Dingo 信封仅 data 键，无 code/msg**）。
 * 对应 {@code ResponseEntity.ok(Map.of("data", pages))}（MiniProgramController:89）——
 * **data 直接为数组**（页面行列表，非 {list:...} 包裹）。
 * 行恒 3 键 page/label/pathParams（{@code DatacubeMiniProgramPagesService.page}:83-89）；
 * pathParams 元素恒 2 键 param_name/param_label（pathParam:91-96）。
 * 模板 yykmendian → pages/index + pages/course_detail；其余（含 yykweishop）→ pages/index + pages/item/espier-detail。
 */
@Schema(name = "DatacubeMiniProgramPagesSuccessEnvelope")
public class DatacubeMiniProgramPagesSuccessEnvelopeDoc {

	@Schema(description = "页面行数组（Dingo 信封，仅 data 键；data 直接为数组）")
	public List<DatacubeMiniProgramPageRowDoc> data;

	@Schema(name = "DatacubeMiniProgramPageRow", description = "页面行（恒 3 键）")
	public static class DatacubeMiniProgramPageRowDoc {

		@Schema(description = "页面路径", example = "pages/item/espier-detail")
		public String page;

		@Schema(description = "页面名称", example = "商品详情页")
		public String label;

		@Schema(description = "路径参数（元素恒 2 键；无参数 → []）")
		public List<DatacubeMiniProgramPathParamDoc> pathParams;
	}

	@Schema(name = "DatacubeMiniProgramPathParam", description = "路径参数（恒 2 键）")
	public static class DatacubeMiniProgramPathParamDoc {

		@Schema(description = "参数名", example = "id")
		public String param_name;

		@Schema(description = "参数说明", example = "商品ID")
		public String param_label;
	}
}