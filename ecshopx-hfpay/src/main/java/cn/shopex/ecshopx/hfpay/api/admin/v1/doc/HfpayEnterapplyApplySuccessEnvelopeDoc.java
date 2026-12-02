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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取入驻信息成功信封（标准 ApiResult，HfpayEnterapplyController.apply，ApiResult&lt;Object&gt;）。
 * 证据：{@code HfpayEnterapplyReadService.getEnterapplyForApply}——company_id eq + distributor_id IS NULL（query 缺省）或 eq
 * + apply_type eq，LIMIT 1；命中 → {@code HfpayEnterapplyRowConverter.enterapplyDetail} 84 键行（见 HfpayEnterapplyApplyRow）；
 * 无命中 → 空形态（见 HfpayEnterapplyApplyEmptyEnvelope，data=[]）。
 */
@Schema(name = "HfpayEnterapplyApplySuccessEnvelope")
public class HfpayEnterapplyApplySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "入驻信息详情行（84 键）")
	public HfpayEnterapplyApplyRowDoc data;
}