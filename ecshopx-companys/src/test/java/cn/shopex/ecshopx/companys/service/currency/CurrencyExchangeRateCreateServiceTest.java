package cn.shopex.ecshopx.companys.service.currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import cn.shopex.ecshopx.companys.domain.CurrencyExchangeRate;
import cn.shopex.ecshopx.companys.mapper.CurrencyExchangeRateMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CurrencyExchangeRateCreateServiceTest {

	private static final long COMPANY_ID = 1001L;

	@BeforeAll
	static void initMybatisPlusTableMetadata() {
		MybatisConfiguration cfg = new MybatisConfiguration();
		TableInfoHelper.initTableInfo(new MapperBuilderAssistant(cfg, ""), CurrencyExchangeRate.class);
	}

	@Mock
	private CurrencyExchangeRateMapper currencyExchangeRateMapper;

	private CompanyDefaultCurrencyService companyDefaultCurrencyService;
	private CurrencyExchangeRateCreateService service;

	@BeforeEach
	void setUp() {
		companyDefaultCurrencyService = new CompanyDefaultCurrencyService(currencyExchangeRateMapper);
		service = new CurrencyExchangeRateCreateService(currencyExchangeRateMapper, companyDefaultCurrencyService);
	}

	@Test
	@DisplayName("合法 HKD 创建成功")
	void createAllowedCurrency() {
		when(currencyExchangeRateMapper.selectOne(any())).thenReturn(null);
		when(currencyExchangeRateMapper.insert(any(CurrencyExchangeRate.class)))
				.thenAnswer(inv -> {
					CurrencyExchangeRate e = inv.getArgument(0);
					e.setId(42L);
					return 1;
				});

		Map<String, Object> out =
				service.create(
						Map.of(
								"currency", "HKD",
								"symbol", "HK$",
								"rate", 0.92,
								"title", "港币"),
						COMPANY_ID);

		assertThat(out.get("currency")).isEqualTo("HKD");
		assertThat(out.get("symbol")).isEqualTo("HK$");
		assertThat(out.get("company_id")).isEqualTo(COMPANY_ID);

		ArgumentCaptor<CurrencyExchangeRate> captor = ArgumentCaptor.forClass(CurrencyExchangeRate.class);
		verify(currencyExchangeRateMapper).insert(captor.capture());
		assertThat(captor.getValue().getCurrency()).isEqualTo("HKD");
	}

	@Test
	@DisplayName("币种代码格式非法拒绝（长度越界/含数字/含中文）")
	void rejectInvalidCurrencyFormat() {
		for (String invalid : new String[] {"R", "ABCDEF", "R1", "人民币", "K R"}) {
			assertThatThrownBy(
							() ->
									service.create(
											Map.of("currency", invalid, "symbol", "￦", "rate", 1),
											COMPANY_ID))
					.isInstanceOf(BadRequestException.class)
					.hasMessageContaining("货币代码格式不正确");
		}

		verify(currencyExchangeRateMapper, never()).insert(any(CurrencyExchangeRate.class));
	}

	@Test
	@DisplayName("手工录入任意合法代码均可创建（不再受预设白名单限制）")
	void anyWellFormedCodePasses() {
		when(currencyExchangeRateMapper.selectOne(any())).thenReturn(null);
		when(currencyExchangeRateMapper.insert(any(CurrencyExchangeRate.class)))
				.thenAnswer(inv -> {
					CurrencyExchangeRate e = inv.getArgument(0);
					e.setId(1L);
					return 1;
				});

		for (String code : new String[] {"CNY", "KRW", "ABCDE", "USDT"}) {
			Map<String, Object> out =
					service.create(Map.of("currency", code, "symbol", "X", "rate", 1), COMPANY_ID);
			assertThat(out.get("currency")).isEqualTo(code);
		}
	}

	@Test
	@DisplayName("韩元可创建且小写代码自动归一为大写")
	void createKoreanWonWithLowercaseInput() {
		when(currencyExchangeRateMapper.selectOne(any())).thenReturn(null);
		when(currencyExchangeRateMapper.insert(any(CurrencyExchangeRate.class)))
				.thenAnswer(inv -> {
					CurrencyExchangeRate e = inv.getArgument(0);
					e.setId(7L);
					return 1;
				});

		Map<String, Object> out =
				service.create(
						Map.of(
								"currency", "krw",
								"symbol", "￦",
								"title", "韩元",
								"rate", 1),
						COMPANY_ID);

		assertThat(out.get("currency")).isEqualTo("KRW");
		assertThat(out.get("symbol")).isEqualTo("￦");
	}

	@Test
	@DisplayName("字典命中时只传代码即可自动补全全称与符号")
	void fillTitleAndSymbolFromCatalogWhenOmitted() {
		when(currencyExchangeRateMapper.selectOne(any())).thenReturn(null);
		when(currencyExchangeRateMapper.insert(any(CurrencyExchangeRate.class)))
				.thenAnswer(inv -> {
					CurrencyExchangeRate e = inv.getArgument(0);
					e.setId(9L);
					return 1;
				});

		Map<String, Object> out = service.create(Map.of("currency", "KRW", "rate", 1), COMPANY_ID);

		assertThat(out.get("currency")).isEqualTo("KRW");
		assertThat(out.get("symbol")).isEqualTo("₩");
		assertThat(out.get("title")).isEqualTo("韩国韩元");
	}

	@Test
	@DisplayName("字典未命中且未传符号时拒绝（自由录入需显式填符号）")
	void rejectMissingSymbolForUnknownCode() {
		assertThatThrownBy(
						() -> service.create(Map.of("currency", "ABCDE", "rate", 1), COMPANY_ID))
				.isInstanceOf(BadRequestException.class)
				.hasMessage("货币符号必填");

		verify(currencyExchangeRateMapper, never()).insert(any(CurrencyExchangeRate.class));
	}

	@Test
	@DisplayName("字典未命中但显式传全称与符号可创建")
	void createUnknownCodeWithExplicitTitleAndSymbol() {
		when(currencyExchangeRateMapper.selectOne(any())).thenReturn(null);
		when(currencyExchangeRateMapper.insert(any(CurrencyExchangeRate.class)))
				.thenAnswer(inv -> {
					CurrencyExchangeRate e = inv.getArgument(0);
					e.setId(10L);
					return 1;
				});

		Map<String, Object> out =
				service.create(
						Map.of(
								"currency", "ABCDE",
								"symbol", "A$",
								"title", "自定义币种",
								"rate", 1),
						COMPANY_ID);

		assertThat(out.get("currency")).isEqualTo("ABCDE");
		assertThat(out.get("symbol")).isEqualTo("A$");
		assertThat(out.get("title")).isEqualTo("自定义币种");
	}

	@Test
	@DisplayName("货币全称超过 20 字符拒绝")
	void rejectTooLongTitle() {
		assertThatThrownBy(
						() ->
								service.create(
										Map.of(
												"currency", "KRW",
												"symbol", "￦",
												"title", "一".repeat(21),
												"rate", 1),
										COMPANY_ID))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("货币全称不能超过 20 个字符");

		verify(currencyExchangeRateMapper, never()).insert(any(CurrencyExchangeRate.class));
	}

	@Test
	@DisplayName("货币符号超过 5 字符拒绝")
	void rejectTooLongSymbol() {
		assertThatThrownBy(
						() ->
								service.create(
										Map.of("currency", "KRW", "symbol", "KRWON1", "rate", 1),
										COMPANY_ID))
				.isInstanceOf(BadRequestException.class)
				.hasMessageContaining("货币符号不能超过 5 个字符");

		verify(currencyExchangeRateMapper, never()).insert(any(CurrencyExchangeRate.class));
	}

	@Test
	@DisplayName("同公司重复 currency 拒绝")
	void rejectDuplicateCurrency() {
		CurrencyExchangeRate existing = new CurrencyExchangeRate();
		existing.setId(1L);
		existing.setCompanyId(COMPANY_ID);
		existing.setCurrency("USD");
		when(currencyExchangeRateMapper.selectOne(any())).thenReturn(existing);

		assertThatThrownBy(
						() ->
								service.create(
										Map.of("currency", "USD", "symbol", "$", "rate", 7),
										COMPANY_ID))
				.isInstanceOf(ResourceException.class)
				.hasMessage("该币种已存在");

		verify(currencyExchangeRateMapper, never()).insert(any(CurrencyExchangeRate.class));
	}

}
