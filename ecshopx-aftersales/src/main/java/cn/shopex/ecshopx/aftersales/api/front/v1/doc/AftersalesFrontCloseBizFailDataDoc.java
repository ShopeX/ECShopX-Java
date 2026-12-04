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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后关闭业务失败 data（message + status_code 422；HTTP 仍 200）。
 * 文案：售后单号必填 / 企业id必填 / 会员id必填（矩阵全角逗号拼接或严格 long 校验）/ 没有售后信息（本租户+用户过滤无行）/ 售后已撤销， 不需要重复操作！（status=4，注意原文空格）/ 售后已驳回， 不需要撤销！（status=3）/ 售后单已被受理,不能撤销,请联系商家处理！（status 5/1/2）/ 售后退款单不存在 / 未查询到更新数据（主表/明细/退款单更新 0 行）。
 */
@Schema(name = "AftersalesFrontCloseBizFailData")
public class AftersalesFrontCloseBizFailDataDoc {

	@Schema(description = "错误文案（九种固定/拼接）", example = "售后单已被受理,不能撤销,请联系商家处理！")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
