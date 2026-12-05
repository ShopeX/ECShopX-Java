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

package cn.shopex.ecshopx.hfpay.api.front.v1.doc;

import cn.shopex.ecshopx.hfpay.api.admin.v1.doc.HfpayEnterapplyApplyRowDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取经销员入驻信息成功信封（标准 ApiResult）。
 * 证据：{@code HfpayDealerController.getInfo} → {@code HfpayEnterapplyReadService.getEnterapplyByCompanyAndUser}
 * （company_id=JWT company + user_id=claims.user_id 等值，hfpay_enterapply_id DESC LIMIT 1）→
 * {@code HfpayEnterapplyRowConverter.enterapplyDetail}（84 键=72 列 + 9 个 *_full_url + 3 个控股股东展开键）。
 * 行 schema 复用同源 admin {@link HfpayEnterapplyApplyRowDoc}（同为 enterapplyDetail 产物；与 applysave 的 72 列 columnNamesData 不同）。
 * 无命中 → 控制器改走 {@code ApiResult.ok(List.of())}，data=[]（见空形态信封）。只读。
 */
@Schema(name = "HfpayUserapplySuccessEnvelope")
public class HfpayUserapplySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "入驻详情行（84 键；created_at/updated_at 格式化 yyyy-MM-dd HH:mm:ss；*_full_url 依赖 import-image-public-base 配置，未配置或路径空则恒空串）",
			oneOf = {HfpayEnterapplyApplyRowDoc.class})
	public Object data;
}