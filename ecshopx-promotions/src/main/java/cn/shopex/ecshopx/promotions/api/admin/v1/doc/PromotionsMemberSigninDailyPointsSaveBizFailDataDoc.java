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
 * 仅 OpenAPI 文档；保存会员签到日常积分配置业务失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsMemberSigninDailyPointsSaveBizFailData")
public class PromotionsMemberSigninDailyPointsSaveBizFailDataDoc {

	@Schema(description = "错误文案（本地化）：日常积分配置无效，请填写非负整数（小数/负数/越界/含 . e E 字符串/非数字）/ 签到规则说明无效（rule_desc 非字符串或 ＞65535 字符）",
			example = "日常积分配置无效，请填写非负整数")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}