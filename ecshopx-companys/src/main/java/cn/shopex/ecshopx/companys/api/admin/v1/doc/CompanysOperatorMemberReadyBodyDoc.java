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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；门店会员就绪（开单前）请求体（2 键），对应
 * {@code OperatorStoreMemberController.postReady} 经 {@code CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver}
 * 合并后实际读取的全部 key。query 与 JSON body 双通道，同名键 body 覆盖 query；
 * {@code @FlexibleBody(required=false)}：空体/非法 JSON/非对象根静默忽略，纯 query 亦可。
 * 两键弱类型 long（Number longValue / 字符串 trim 解析，非数值/空串归 0）；
 * ≤0 分别报「请指定会员」「请选择门店」（HTTP 200 + 422）。
 */
@Schema(
		name = "CompanysOperatorMemberReadyBody",
		description = "门店会员就绪请求体（2 键；query 与 body 双通道等价合并，同名键 body 优先；body 可整体省略）")
public class CompanysOperatorMemberReadyBodyDoc {

	@Schema(
			description = "会员 ID（弱类型 long，缺省 0）。≤0 报「请指定会员」；members 无匹配行/跨租户报「未找到该会员」",
			example = "501")
	public Long user_id;

	@Schema(
			description =
					"门店 ID（弱类型 long，缺省 0）。≤0 报「请选择门店」；登记时拼接 offlinePlatIdSuffix（缺省 -off）作为数云 shopId",
			example = "129")
	public Long distributor_id;
}