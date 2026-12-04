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
 * 仅 OpenAPI 文档；秒杀小程序码业务失败 data（message + status_code，无 code 键）。
 * status_code 通常 422；**未绑定授权分支 BadRequestException(msg,400) 嵌入 400**（HTTP 仍 200）。
 */
@Schema(name = "PromotionsSeckillWxcodeBizFailData")
public class PromotionsSeckillWxcodeBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：参数非法（scene URL 编码后 >32 字符）/"
			+ " 当前账号未绑定公众号或小程序，请先授权绑定（weapp 查无/authorizer_appid 空，**status_code=400**）/"
			+ " 小程序页面尚未发布或未通过审核（微信 errcode 41030）/ 获取小程序码失败：响应为空 / 获取小程序码失败（JSON 错误体不可解析或无 errmsg）/"
			+ " {微信 errmsg 透传}（其他 errcode；WxErrorException 经 WxJavaExceptions.toResource → errmsg，缺省「微信接口调用失败」）",
			example = "小程序页面尚未发布或未通过审核")
	public String message;

	@Schema(description = "嵌入状态码：422（默认）或 400（仅未绑定授权分支）；HTTP 仍为 200", example = "422")
	public Integer status_code;
}
