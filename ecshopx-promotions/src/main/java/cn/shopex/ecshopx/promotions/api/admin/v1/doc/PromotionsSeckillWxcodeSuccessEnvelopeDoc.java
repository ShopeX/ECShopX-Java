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
 * 仅 OpenAPI 文档；秒杀小程序码成功信封（标准 ApiResult，SeckillActivityWxaCodeService.getSeckillWxaCode）。
 * data 恒 1 键 code（JPEG data URI）。scene=sid={seckill_id trim}&stype={normal→1 其他→2}[&dtid={非0 distributor_id}]（URL 编码，>32 字符 → 422「参数非法」）；
 * page=pages/index、width=430、env=release、auto_color=true；appid 取 weapp 表 company_id+template_name=yykweishop+deleted_at IS NULL 的 authorizer_appid。
 * 第三方副作用：微信 getwxacodeunlimit（WxJava，accessToken 由运行时管理）；本地只读 weapp 单行。GET 不触发 @ShopLog。
 * @Activated(routeAlias="Promotions.seckill.wxcode")。
 */
@Schema(name = "PromotionsSeckillWxcodeSuccessEnvelope")
public class PromotionsSeckillWxcodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PromotionsSeckillWxcodeDataDoc data;

	@Schema(name = "PromotionsSeckillWxcodeData")
	public static class PromotionsSeckillWxcodeDataDoc {

		@Schema(description = "小程序码 JPEG data URI（data:image/jpg;base64,{Base64 JPEG 字节}；430px）",
				example = "data:image/jpg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD...")
		public String code;
	}
}
