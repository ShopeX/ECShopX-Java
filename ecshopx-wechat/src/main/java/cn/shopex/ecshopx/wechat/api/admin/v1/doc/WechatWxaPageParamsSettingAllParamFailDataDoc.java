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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存页面配置全集参数失败 data（message + status_code 400，无 code 键；HTTP 仍 200；方法级 DINGO_400）。
 */
@Schema(name = "WechatWxaPageParamsSettingAllParamFailData")
public class WechatWxaPageParamsSettingAllParamFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（JWT company_id 缺失/非数字）/ 小程序模板不存在 / 选择的小程序模板不存在（fallback domain 空或非法 JSON）/ config 须为合法 JSON（缺失/null/非法串/元素或值非对象/标量）", example = "config 须为合法 JSON")
	public String message;

	@Schema(description = "嵌入状态码，固定 400（方法级 DINGO_400；HTTP 仍为 200）", example = "400")
	public Integer status_code;
}
