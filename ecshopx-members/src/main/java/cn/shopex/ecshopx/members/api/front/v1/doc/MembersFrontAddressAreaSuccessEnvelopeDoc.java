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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 地区 JSON 成功信封（标准 ApiResult，front MembersController.getAddressArea）。
 * 证据：{@code MemberAddressAreaService.getAddressArea}——classpath static/district.json 解析透传
 * （34 省节点三层树；文件缺失/解析失败 → data=[]，不抛错）。**data 直接为省节点数组**。只读静态资源，无 DB。
 */
@Schema(name = "MembersFrontAddressAreaSuccessEnvelope")
public class MembersFrontAddressAreaSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(arraySchema = @Schema(description = "省节点数组（三层树；文件缺失/解析失败 → []）"),
			schema = @Schema(implementation = MembersFrontDistrictNodeDoc.class))
	public List<MembersFrontDistrictNodeDoc> data;
}
