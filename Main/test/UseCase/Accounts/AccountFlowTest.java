package UseCase.Accounts;

import App.FileUserDataAccessObject;
import Entity.UserFactory;
import InterfaceAdapter.Login.LoginController;
import InterfaceAdapter.Login.LoginPresenter;
import InterfaceAdapter.Login.LoginViewModel;
import InterfaceAdapter.LoggedIn.LoggedInViewModel;
import InterfaceAdapter.SignUp.SignUpController;
import InterfaceAdapter.SignUp.SignUpPresenter;
import InterfaceAdapter.SignUp.SignUpViewModel;
import InterfaceAdapter.ViewManagerModel;
import UseCase.Login.LoginInteractor;
import UseCase.SignUp.SignUpInteractor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AccountFlowTest {
    @TempDir Path temp;

    private final UserFactory factory = new UserFactory();
    private final LoginViewModel loginState = new LoginViewModel();
    private final SignUpViewModel signUpState = new SignUpViewModel();
    private final LoggedInViewModel loggedInState = new LoggedInViewModel();
    private final ViewManagerModel navigation = new ViewManagerModel();

    private FileUserDataAccessObject users;
    private SignUpController signUp;
    private LoginController login;

    @BeforeEach
    void wireUseCases() {
        users = new FileUserDataAccessObject(temp.resolve("users.csv").toString(), factory);
        signUp = new SignUpController(new SignUpInteractor(users,
                new SignUpPresenter(navigation, signUpState, loginState), factory));
        login = new LoginController(new LoginInteractor(users,
                new LoginPresenter(navigation, loggedInState, loginState)));
    }

    @Test
    void signUpPersistsUserAndPrefillsLoginThenLoginOpensDashboard() {
        signUp.execute("alice", "Good123", "Good123");
        assertEquals("alice", loginState.getState().getUsername());
        assertEquals(LoginViewModel.VIEW_NAME, navigation.getCurrentViewName());

        FileUserDataAccessObject reopened =
                new FileUserDataAccessObject(temp.resolve("users.csv").toString(), factory);
        assertEquals("Good123", reopened.get("alice").getPassword());

        loginState.getState().setPassword("Good123");
        login.execute("alice", "Good123");
        assertEquals("alice", users.getCurrentUsername());
        assertEquals("alice", loggedInState.getState().getUsername());
        assertEquals("", loginState.getState().getPw());
        assertEquals(LoggedInViewModel.VIEW_NAME, navigation.getCurrentViewName());
    }

    @ParameterizedTest
    @CsvSource({
        "'', Good123, Good123, Username cannot be empty",
        "alice, '', '', Password cannot be empty",
        "alice, Ab1, Ab1, Password has to contain at least 6 letters",
        "alice, ABC123, ABC123, Password has to contain at least one lower case letter",
        "alice, abc123, abc123, Password has to contain at least one upper case letter",
        "alice, Abcdef, Abcdef, Password has to contain at least one number",
        "alice, Good123, Good124, Passwords don't match"
    })
    void signUpRejectsInvalidInput(String name, String password, String repeat, String message) {
        signUp.execute(name, password, repeat);
        assertEquals(message, signUpState.getState().getUsernameError());
        assertFalse(users.existsByName(name));
        assertEquals("", navigation.getCurrentViewName());
    }

    @Test
    void duplicateSignUpPreservesOriginalPassword() {
        users.save(factory.create("alice", "Good123"));
        signUp.execute("alice", "Other123", "Other123");
        assertEquals("User already exists", signUpState.getState().getUsernameError());
        assertEquals("Good123", users.get("alice").getPassword());
    }

    @Test
    void loginReportsUnknownUserAndWrongPasswordWithoutStartingSession() {
        login.execute("alice", "Good123");
        assertTrue(loginState.getState().getLoginError().contains("does not exist"));
        assertNull(users.getCurrentUsername());

        users.save(factory.create("alice", "Good123"));
        login.execute("alice", "Wrong123");
        assertTrue(loginState.getState().getLoginError().contains("Incorrect password"));
        assertNull(users.getCurrentUsername());
        assertEquals("", navigation.getCurrentViewName());
    }

    @Test
    void canNavigateBetweenLoginAndSignUp() {
        login.switchToSignUpView();
        assertEquals(SignUpViewModel.VIEW_NAME, navigation.getCurrentViewName());
        signUp.switchToLoginView();
        assertEquals(LoginViewModel.VIEW_NAME, navigation.getCurrentViewName());
    }
}
