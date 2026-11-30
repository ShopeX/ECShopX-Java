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
import java.util.List;

/**
 * 仅 OpenAPI 文档；配置固定的自提地址请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.setSelfdeliveryAddress} → normalizeSelfdeliveryAddreeList
 * （仅读 addreeList 一键[源码拼写 addree]；缺失/null/空数组/非数组/元素非对象 →「地址参数有误」422）→
 * validateSelfdeliveryRows（行 5 键 null 或 String.valueOf trim 空 → 对应文案 422）；行其余键原样透传存储。
 */
@Schema(
		name = "CompanysSelfdeliveryAddressSetBody",
		description = "配置固定的自提地址请求体（仅 addreeList 一键生效[源码拼写 addree]；整表覆盖写入）")
public class CompanysSelfdeliveryAddressSetBodyDoc {

	@Schema(
			description = "自提地址行数组（必填；缺失/null/空数组/非数组/元素非对象均「地址参数有误」422；"
					+ "行 5 键必填，其余键原样透传存储；JSON body 传入[query 字符串形态无法构成数组]）",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public List<CompanysSelfdeliveryAddressSetRowDoc> addreeList;

	@Schema(name = "CompanysSelfdeliveryAddressSetRow")
	public static class CompanysSelfdeliveryAddressSetRowDoc {

		@Schema(description = "收货人姓名（必填；null/trim 空「收货人姓名不能为空」422）", example = "张三",
				requiredMode = Schema.RequiredMode.REQUIRED)
		public Object username;

		@Schema(description = "手机号（必填；null/trim 空「手机号不能为空」422）", example = "13800138000",
				requiredMode = Schema.RequiredMode.REQUIRED)
		public Object telephone;

		@Schema(description = "地区 ID（必填；null/trim 空「地区不能为空」422）", example = "310100",
				requiredMode = Schema.RequiredMode.REQUIRED)
		public Object regions_id;

		@Schema(description = "详细地址（必填；null/trim 空「详细地址不能为空」422）", example = "某某路 100 号",
				requiredMode = Schema.RequiredMode.REQUIRED)
		public Object adrdetail;

		@Schema(description = "地区（必填；null/trim 空「地区不能为空」422；形态由调用方决定，原样存储）",
				example = "[\"上海市\",\"上海市\",\"黄浦区\"]", requiredMode = Schema.RequiredMode.REQUIRED)
		public Object regions;
	}
}