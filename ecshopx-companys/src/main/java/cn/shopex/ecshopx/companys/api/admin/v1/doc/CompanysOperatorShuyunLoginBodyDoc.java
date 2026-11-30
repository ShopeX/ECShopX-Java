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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；数云登录请求体（3 键），对应
 * {@code OperatorsController.shuyunLogin} 经 {@code CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver}
 * 合并后转发的 code（仅 containsKey 时）/token/yzm；logintype 强制 shuyunadmin。
 * query 与 JSON body 双通道，同名键 body 覆盖 query；{@code @FlexibleBody} 缺省 required=true：空体报「请求体不能为空」。
 * token/yzm 供 checkImgCode（ADMIN_LOGIN_CHECK_LEVEL=img_code 时校验）；code 供数云网关换票。
 */
@Schema(
		name = "CompanysOperatorShuyunLoginBody",
		description = "数云登录请求体（3 键；query 与 body 双通道等价合并，同名键 body 优先；logintype 强制 shuyunadmin）")
public class CompanysOperatorShuyunLoginBodyDoc {

	@Schema(
			description =
					"数云 OAuth 授权码（可选；键存在即触发网关换票，空白且键存在报「接口请求超时或失败」；"
							+ "测试码 shopextest1→admin、shopextest2→staff）",
			example = "shopextest2")
	public String code;

	@Schema(
			description = "图形验证码 token（仅 ADMIN_LOGIN_CHECK_LEVEL=img_code 时必填；空白报「请输入token」）",
			example = "9f2c4a1e7b3d5f8091a2b3c4d5e6f708")
	public String token;

	@Schema(description = "图形验证码（仅 img_code 级别必填；空白报「请输入vcode」，不符报「图形验证码错误」）", example = "A3K9")
	public String yzm;
}