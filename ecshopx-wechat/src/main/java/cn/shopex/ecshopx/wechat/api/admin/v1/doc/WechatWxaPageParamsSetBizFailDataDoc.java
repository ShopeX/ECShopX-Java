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
 * 仅 OpenAPI 文档；保存页面挂件配置参数/业务失败 data（message + status_code 400，无 code 键；HTTP 仍 200；方法级 DINGO_400）。
 */
@Schema(name = "WechatWxaPageParamsSetBizFailData")
public class WechatWxaPageParamsSetBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（JWT company_id 缺失/非数字）/ 小程序模板不存在 / params 须为 JSON 对象或数组（字符串非法 JSON/标量/其他类型）", example = "params 须为 JSON 对象或数组")
	public String message;

	@Schema(description = "嵌入状态码，固定 400（方法级 DINGO_400；HTTP 仍为 200）", example = "400")
	public Integer status_code;
}
