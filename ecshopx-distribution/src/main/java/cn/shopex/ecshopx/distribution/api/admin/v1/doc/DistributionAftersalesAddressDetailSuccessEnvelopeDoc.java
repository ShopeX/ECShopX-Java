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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取店铺售后地址详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(addrRow)}，
 * DistributorAftersalesAddressController:518-520）。data 即地址详情行（DistributionAftersalesAddressDetailRow，23 固定键 + 条件 *_lang）。
 * 地址不存在 → ResourceException「地址不存在」→ 200 嵌入 422。只读查询。本方法无 @Activated。
 */
@Schema(name = "DistributionAftersalesAddressDetailSuccessEnvelope")
public class DistributionAftersalesAddressDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "地址详情行（23 固定键 + 条件 *_lang）")
	public DistributionAftersalesAddressDetailRowDoc data;
}