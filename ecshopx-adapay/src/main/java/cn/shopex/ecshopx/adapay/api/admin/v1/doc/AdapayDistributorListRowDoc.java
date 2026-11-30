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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺列表行（admin 形态），对应
 * {@code DistributorListQueryService.listDistributorIdAndNameByCompanyPaged}
 * （distributor_id + name 两键）。dealer 形态元素为 JWT distributor_ids 原样透传
 * （通常同形 {name,distributor_id}，见 AdapayDistributorListSuccessEnvelopeDoc）。
 */
@Schema(name = "AdapayDistributorListRow", description = "店铺列表行（admin 形态固定两键）")
public class AdapayDistributorListRowDoc {

	@Schema(description = "店铺 id（distribution_distributor.distributor_id）", example = "1")
	public Long distributor_id;

	@Schema(description = "店铺名称", example = "示例店铺")
	public String name;
}