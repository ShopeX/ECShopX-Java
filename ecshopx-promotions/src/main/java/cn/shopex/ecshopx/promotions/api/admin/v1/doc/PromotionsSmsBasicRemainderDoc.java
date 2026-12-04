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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；data.sms_remainder——Prism sms.newinfo 第三方响应根对象整包透传
 * （ShopexPrismSmsSignClient.getSmsRemainder：objectMapper.convertValue(root, Map)）。
 * 键集证据：ecshopx-api Sms.php @SWG（PHP 同源透传）+ shopex_sms.vue（info.all_residual）+ 用户确认真实样例；
 * Prism 后续新增键运行时仍透传，schema 以样例键为准。
 * **响应空/非法 JSON/根非对象/res=="fail"/转换失败 → 整个 sms_remainder=null**（记日志不报错）。
 */
@Schema(name = "PromotionsSmsBasicRemainder")
public class PromotionsSmsBasicRemainderDoc {

	@Schema(description = "网关消息码（成功样例 \"1\"）", example = "1")
	public String msg;

	@Schema(description = "判别键：succ 成功；fail → 整个 sms_remainder 置 null", example = "succ")
	public String res;

	@Schema(description = "余额信息")
	public PromotionsSmsBasicRemainderInfoDoc info;
}
