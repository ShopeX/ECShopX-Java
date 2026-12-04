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
 * 仅 OpenAPI 文档；设置短信签名业务/参数失败 data（message + status_code，无 code 键）。
 * status_code：400（方法级 DINGO_400 校验族）/ 422（ResourceException 记录不存在）/ 403（Prism ForbiddenException）。
 */
@Schema(name = "PromotionsSmsSignSaveBizFailData")
public class PromotionsSmsSignSaveBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：签名长度为3到20字・非法签名（禁用词）/签名中含有非法字符（【】）（**400**）/"
			+ " 记录不存在（UPDATE 0 行，**422**）/ 登录有误,请重新登录・请重新登录（Prism 会话，**403**）/"
			+ " 获取Prism永久令牌失败（**403**）/ 添加短信签名失败（newbytoken 无响应/res=error，**403**）/"
			+ " 请求更新接口出错（updatebytoken 无响应/根非对象，**403**）/ {Prism data 文案透传}（updatebytoken res=error，**403**）",
			example = "签名长度为3到20字")
	public String message;

	@Schema(description = "嵌入状态码：400（校验）/ 422（记录不存在）/ 403（Prism 失败族）；HTTP 仍为 200", example = "400")
	public Integer status_code;
}
