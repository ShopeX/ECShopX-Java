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

package cn.shopex.ecshopx.espier.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 街道社区列表成功信封（**非标准 ApiResult**：Map.of(data,list) 直出，恒仅 data 一键，无 code/msg）。
 * 类级 @FrontNoAuth 公开；company_id 三级解析（拦截器属性/claims/query），全缺 → 401 Dingo 401001。
 * 过滤：receiver_state/city/district 任一非空才启用三 LIKE（area 先去「区」字）；distributor_id[] 多值 OR LIKE ,id,；裸 distributor_id 重复取末值单值（负数忽略条件）；两形式均缺省 → LIKE ,0,。只读。
 */
@Schema(name = "EspierFrontSubdistrictSuccessEnvelope", description = "街道社区裸信封（仅 data 键，无 code/msg）")
public class EspierFrontSubdistrictSuccessEnvelopeDoc {

	@io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(implementation = EspierFrontSubdistrictTopNodeDoc.class))
	public java.util.List<Object> data;

	@Schema(name = "EspierFrontSubdistrictTopNode", allOf = {EspierFrontSubdistrictNodeDoc.class})
	public static class EspierFrontSubdistrictTopNodeDoc {

		@io.swagger.v3.oas.annotations.media.ArraySchema(schema = @Schema(implementation = EspierFrontSubdistrictNodeDoc.class))
		public java.util.List<Object> children;
	}
}
